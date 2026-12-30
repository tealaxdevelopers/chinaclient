"""
cnclient_api.py - single-file Python client for the ChinaClient AiBridge HTTP API.

No dependencies (Python 3 standard library only). Paste this file into your
project or script. Requires the AiBridge module to be ON in the game.

Usage:
    from cnclient_api import AiBridge

    cc = AiBridge()                 # 127.0.0.1:1029 by default
    cc.port = 1029                  # or cc.port = "1029"
    cc.token = ""                   # same as AiBridge "Token" setting (optional)

    print(cc.state())
    print(cc.world())               # nearby players, holes, counts, baritone
    cc.path_to(100, 64, 200)        # baritone goto (needs baritone mod)
    cc.cancel_path()
    cc.rotate(yaw=90, pitch=0)
    cc.move(forward=1, sprint=True)
    cc.stop()
    cc.click("left")
    cc.enable("KillAura")
    cc.set("Aura", "Range", 4.5)
    cc.packet("swap")
    cc.say("hello")
    cc.add_rule("block", "in", "minecraft:select_advancements_tab")

All methods return the decoded JSON dict (or list/dict from the response).
Errors raise AiBridgeError with .status, .message and .body.
"""

import json
import math
import urllib.error
import urllib.parse
import urllib.request

__all__ = ["AiBridge", "AiBridgeError"]


class AiBridgeError(Exception):
    """Raised when the API returns an error or cannot be reached."""

    def __init__(self, status, message, body=None):
        super().__init__("AiBridge error %s: %s" % (status, message))
        self.status = status
        self.message = message
        self.body = body


class AiBridge:
    def __init__(self, port=1029, host="127.0.0.1", token="", timeout=10.0):
        self.host = host
        self.port = port
        self.token = token
        self.timeout = timeout

    # ------------------------------------------------------------------
    # Low level HTTP
    # ------------------------------------------------------------------

    @property
    def url(self):
        return "http://%s:%d" % (self.host, int(self.port))

    def _base_url(self):
        try:
            return self.url
        except (ValueError, OverflowError) as err:
            raise AiBridgeError(0, "bad port %r (%s)" % (self.port, err)) from None

    def __repr__(self):
        return "AiBridge(%r)" % self.url

    def request(self, method, path, body=None, params=None):
        """Send one request. path like '/state'. body is a dict or None."""
        url = self._base_url() + path
        if params:
            clean = {k: v for k, v in params.items() if v is not None}
            if clean:
                url += "?" + urllib.parse.urlencode(clean)
        data = None
        headers = {"Accept": "application/json"}
        if body is not None:
            data = json.dumps(body).encode("utf-8")
            headers["Content-Type"] = "application/json"
        if self.token:
            headers["X-Token"] = str(self.token)
        req = urllib.request.Request(url, data=data, headers=headers, method=method.upper())
        try:
            with urllib.request.urlopen(req, timeout=self.timeout) as resp:
                raw = resp.read().decode("utf-8", "replace")
                return json.loads(raw) if raw else {}
        except urllib.error.HTTPError as err:
            raw = err.read().decode("utf-8", "replace")
            parsed = None
            try:
                parsed = json.loads(raw) if raw else None
            except ValueError:
                parsed = None
            message = raw or err.reason
            if isinstance(parsed, dict) and parsed.get("error"):
                message = parsed["error"]
            raise AiBridgeError(err.code, message, parsed) from None
        except urllib.error.URLError as err:
            raise AiBridgeError(0, "cannot reach %s (%s)" % (self._base_url(), err.reason)) from None
        except TimeoutError:
            raise AiBridgeError(0, "timeout talking to %s" % self._base_url()) from None

    def get(self, path, **params):
        return self.request("GET", path, params=params)

    def post(self, path, body=None):
        return self.request("POST", path, body=body if body is not None else {})

    # ------------------------------------------------------------------
    # State and logs
    # ------------------------------------------------------------------

    def state(self):
        """Player and client state: connected, x/y/z, yaw/pitch, health, ..."""
        return self.get("/state")

    def position(self):
        """Return (x, y, z) as a tuple."""
        s = self.state()
        return s.get("x"), s.get("y"), s.get("z")

    def packets(self, limit=50):
        """Recent packets. Returns the list of packet entries."""
        return self.get("/packets", limit=limit).get("packets", [])

    def chat_log(self, limit=50):
        """Recent chat lines. Returns the list of {time, text} entries."""
        return self.get("/chat", limit=limit).get("chat", [])

    # ------------------------------------------------------------------
    # Modules
    # ------------------------------------------------------------------

    def modules(self, enabled=None, filter=None):
        """List modules. enabled=True -> only enabled ones. filter is a name part."""
        if enabled is not None:
            enabled = "true" if enabled else None
        return self.get("/modules", enabled=enabled, filter=filter).get("modules", [])

    def module(self, name):
        """One module with its settings."""
        return self.get("/modules", name=name).get("module", {})

    def enable(self, name):
        return self.post("/module", {"name": name, "enabled": True})

    def disable(self, name):
        return self.post("/module", {"name": name, "enabled": False})

    def toggle(self, name):
        return self.post("/module", {"name": name, "toggle": True})

    def set(self, name, setting, value):
        """Change one setting of a module. value can be bool, number, string or enum name."""
        return self.post("/module", {"name": name, "setting": setting, "value": value})

    set_setting = set

    # ------------------------------------------------------------------
    # Camera
    # ------------------------------------------------------------------

    def rotate(self, yaw=None, pitch=None, delta_yaw=None, delta_pitch=None):
        """Set camera angles (degrees) or turn by a delta. Pitch is clamped to +-90."""
        return self.post(
            "/rotate",
            {"yaw": yaw, "pitch": pitch, "deltaYaw": delta_yaw, "deltaPitch": delta_pitch},
        )

    def look_at(self, x, y, z, eye_height=1.62):
        """Turn the camera toward world point (x, y, z)."""
        s = self.state()
        dx = x - s["x"]
        dy = y - (s["y"] + eye_height)
        dz = z - s["z"]
        yaw = math.degrees(math.atan2(dz, dx)) - 90.0
        pitch = -math.degrees(math.atan2(dy, math.hypot(dx, dz)))
        return self.rotate(yaw=yaw, pitch=pitch)

    # ------------------------------------------------------------------
    # Movement (stays active until stop() or another move call)
    # ------------------------------------------------------------------

    def move(self, forward=None, strafe=None, jump=None, sneak=None, sprint=None):
        """Hold movement keys. forward: 1 = front, -1 = back. strafe: 1 = right, -1 = left.
        jump/sneak/sprint: True/False. Values are kept until stop()."""
        body = {
            "forward": forward,
            "strafe": strafe,
            "jump": jump,
            "sneak": sneak,
            "sprint": sprint,
        }
        body = {k: v for k, v in body.items() if v is not None}
        return self.post("/move", body)

    def stop(self):
        """Release all movement keys."""
        return self.post("/move", {"stop": True})

    # ------------------------------------------------------------------
    # Mouse
    # ------------------------------------------------------------------

    def click(self, button="left", action="click"):
        """button: 'left' or 'right'. action: 'click', 'press' or 'release'."""
        return self.post("/click", {"button": button, "action": action})

    def left_click(self):
        return self.click("left", "click")

    def right_click(self):
        return self.click("right", "click")

    def press(self, button="left"):
        return self.click(button, "press")

    def release(self, button="left"):
        return self.click(button, "release")

    # ------------------------------------------------------------------
    # Packets
    # ------------------------------------------------------------------

    def send_packet(self, packet_type, **fields):
        """Send a raw action packet. packet_type: chat, command, swing, use, slot,
        drop, swap, move. Extra fields go into the request body, for example
        send_packet('slot', slot=3) or send_packet('move', yaw=90)."""
        body = {"type": packet_type}
        body.update({k: v for k, v in fields.items() if v is not None})
        return self.post("/packet", body)

    packet = send_packet

    def say(self, text):
        """Send a chat message (uses the chat packet action)."""
        return self.send_packet("chat", text=text)

    def command(self, command):
        """Run a command, with or without a leading '/'."""
        return self.send_packet("command", command=command)

    def swing(self, hand="main"):
        return self.send_packet("swing", hand=hand)

    def use(self, hand="main"):
        return self.send_packet("use", hand=hand)

    def swap_hands(self):
        return self.send_packet("swap")

    def drop(self, all=False):
        return self.send_packet("drop", all=bool(all))

    def select_slot(self, slot):
        """Select a hotbar slot (0-8)."""
        return self.send_packet("slot", slot=int(slot))

    def send_move(self, x=None, y=None, z=None, yaw=None, pitch=None, on_ground=None):
        """Send one position/rotation packet. Missing values use the current player values."""
        return self.send_packet(
            "move", x=x, y=y, z=z, yaw=yaw, pitch=pitch, onGround=on_ground
        )

    # ------------------------------------------------------------------
    # World snapshot and pathfinding
    # ------------------------------------------------------------------

    def world(self):
        """Nearby players, holes, item counts and baritone status."""
        return self.get("/world")

    def path_status(self):
        """Baritone status: available, pathing, paused and goal."""
        return self.get("/path")

    def path_to(self, x, y, z):
        """Ask baritone to walk to the block position (x, y, z)."""
        return self.post("/path", {"x": x, "y": y, "z": z})

    def cancel_path(self):
        """Stop the current baritone path."""
        return self.post("/path", {"cancel": True})

    def reconnect(self):
        """Ask the client to reconnect to the server."""
        return self.post("/reconnect")

    def send_chat(self, text):
        """Send a chat line through the HTTP chat endpoint (needs AllowChat ON)."""
        req = urllib.request.Request(
            self._base_url() + "/chat",
            data=str(text).encode("utf-8"),
            headers=self._headers(),
            method="POST",
        )
        try:
            with urllib.request.urlopen(req, timeout=self.timeout) as resp:
                raw = resp.read().decode("utf-8", "replace")
                return json.loads(raw) if raw else {}
        except urllib.error.HTTPError as err:
            raw = err.read().decode("utf-8", "replace")
            parsed = None
            try:
                parsed = json.loads(raw) if raw else None
            except ValueError:
                parsed = None
            message = raw or err.reason
            if isinstance(parsed, dict) and parsed.get("error"):
                message = parsed["error"]
            raise AiBridgeError(err.code, message, parsed) from None
        except urllib.error.URLError as err:
            raise AiBridgeError(0, "cannot reach %s (%s)" % (self.url, err.reason)) from None

    def _headers(self):
        headers = {"Accept": "application/json"}
        if self.token:
            headers["X-Token"] = str(self.token)
        return headers

    # ------------------------------------------------------------------
    # Packet rules
    # ------------------------------------------------------------------

    def rules(self):
        """List active packet rules."""
        return self.get("/packets/rules").get("rules", [])

    def add_rule(self, action="block", direction="out", name=None, **fields):
        """Add a packet rule.
        action 'block': cancel the packet. direction: 'out', 'in' or 'both'.
        action 'modify': change an outgoing move packet; fields x, y, z, yaw, pitch,
        onGround. name 'move' (or 'minecraft:move_player') matches the move packet.
        Returns the rule dict (with its 'id')."""
        body = {"action": action, "dir": direction, "name": name or ""}
        body.update({k: v for k, v in fields.items() if v is not None})
        return self.post("/packets/rules", body).get("rule", {})

    def block(self, name, direction="both"):
        """Shortcut: block packets with this protocol name."""
        return self.add_rule("block", direction, name)

    def modify_move(self, **fields):
        """Shortcut: modify outgoing move packets. Fields: x, y, z, yaw, pitch, onGround."""
        return self.add_rule("modify", "out", "move", **fields)

    def remove_rule(self, rule_id):
        """Remove one rule by its id."""
        return self.post("/packets/rules/remove", {"id": int(rule_id)})

    def clear_rules(self):
        """Remove all packet rules."""
        return self.post("/packets/rules/clear")
