 










package recovered.modules.combat;

public class AutoLogout extends xC {
    
    private final bN distance; 
    private final bu logoutFrom; 
    private final rR pearls; 
    private final rR snowballs; 
    private final rR arrows; 
    private final rR fishRods; 
    private final rR potions; 
    private final AQ ignoreFriends; 
    private final AQ invisible; 
    private final bF disconnectMessage; 
    private final AQ logoutOnKey; 
    private final bE logoutKey; 
    private final AQ disableOnLogout; 

    public AutoLogout() {
        super(eu.B(2, false, zO.c));
        this.distance = new bN(this, "Distance"); 
        this.logoutFrom = new bu(this, "Logout From");
        this.pearls = new rR(this.logoutFrom, "Pearls");
        this.snowballs = new rR(this.logoutFrom, "Snowballs");
        this.arrows = new rR(this.logoutFrom, "Arrows");
        this.fishRods = new rR(this.logoutFrom, "Fish Rods");
        this.potions = new rR(this.logoutFrom, "Potions");
        this.ignoreFriends = new AQ(this, "Ignore Friends");
        this.invisible = new AQ(this, "Invisible");
        this.disconnectMessage = new bF(this, "Disconnect Message");
        this.logoutOnKey = new AQ(this, "Logout on Key");
        this.logoutKey = new bE(this, "Logout Key");
        this.disableOnLogout = new AQ(this, "Disable On Logout");
    }

    @EventHandler
    
    public native void j(Y5 var1);

    @EventHandler
    
    public native void W(Yh var1);

    
    private native boolean z(long var1, ff var3);

    
    private native void J(Object[] var1);

}

 































