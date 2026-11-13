package dev.tealaxdev.china.pb;

import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class PbSessionManager {
   private static final ConcurrentMap<PbSession, Boolean> SESSIONS = new ConcurrentHashMap<>();

   private PbSessionManager() {
   }

   public static void add(PbSession session) {
      SESSIONS.put(session, Boolean.TRUE);
   }

   public static void remove(PbSession session) {
      SESSIONS.remove(session);
   }

   public static Collection<PbSession> sessions() {
      return SESSIONS.keySet();
   }

   public static int size() {
      return SESSIONS.size();
   }
}
