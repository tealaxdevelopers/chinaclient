 















package recovered.modules.client;

import java.util.HashSet;
import java.util.OptionalInt;

public class Teams extends xC {
    private final HashSet<CEs> r;
    private static boolean E;

    public Teams() {
        
        super(eu.B("Teams", false, zO.r));

        
        this.r = new HashSet<>();
    }

    public void R() {
        super.R();
        this.r.clear();
    }

    public void W() {
        super.W();
        this.r.clear();
    }

    @EventHandler
    public void G(Yl var1) {
        this.r.clear();
    }

    @EventHandler
    public void v(Yr var1) {
        this.r.clear();
    }

    @EventHandler
    public void Y(Ya var1) {
        this.r.clear();
    }

    @EventHandler
    public void L(Y5 param1) {
        if (!this.k()) {
            return;
        }

        vq scoreboard = ia.N().t();
        ez team = scoreboard.m(an.L.B().H());
        OptionalInt teamColor = team == null ? OptionalInt.empty() : team.B();

        for (CEs player : an.L.j().d()) {
            if (player == an.L.B()) {
                continue;
            }
            if (team != null && f(new Object[]{team, teamColor, scoreboard, player.H(), 0L})) {
                this.r.add(player);
            } else {
                this.r.remove(player);
            }
        }
    }

    private static boolean f(Object[] param0) {
        ez team = (ez) param0[0];
        OptionalInt teamColor = (OptionalInt) param0[1];
        vq scoreboard = (vq) param0[2];
        String playerName = (String) param0[3];

        if (team.n().contains(playerName)) {
            return true;
        }
        if (teamColor.isPresent()) {
            ez playerTeam = scoreboard.m(playerName);
            return playerTeam != null && playerTeam.B().equals(teamColor);
        }
        return false;
    }

    public boolean d(CEs param1) {
        if (!this.L()) {
            return false;
        }
        return this.r.contains(param1);
    }

    public static void I(boolean var0) {
        E = var0;
    }

    public static boolean x() {
        return E;
    }

    public static boolean V() {
        boolean var0 = x();
        return !var0;
    }

}

 




