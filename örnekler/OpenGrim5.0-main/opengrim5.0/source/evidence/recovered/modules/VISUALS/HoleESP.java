 















package recovered.modules.visuals;

import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

public class HoleESP extends xC implements F5 {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(HoleESP.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(HoleESP.class, site, args); }

    private static final long a;
    private static final vQ V;
    private final bZ selectSetting;
    private final ri modeEntry;
    private final ri modeEntry2;
    private final bN sliderSetting;
    private final bN sliderSetting2;
    private final AQ modeSetting;
    private final bN sliderSetting3;
    private final AQ modeSetting2;
    private final AQ modeSetting3;
    private final AQ modeSetting4;
    private final AQ modeSetting5;
    private final AQ modeSetting6;
    private final AQ modeSetting7;
    private final AQ modeSetting8;
    private final AG colorSetting;
    private final AG colorSetting2;
    private final AG colorSetting3;
    private final AG colorSetting4;
    private final vs D;
    private final RS A;
    private final Map<B5, Pz> S;

    public HoleESP() {
        block4: {
            boolean bl;
            long l;
            block6: {
                block5: {
                    l = b ^ 0x58119BBD63EFL;
                    super(eu.B((int)HoleESP.a("o", (int)28555, (long)(0x74F900CC4FD09DD5L ^ l)), (boolean)false, (zO)zO.Z));
                    this.selectSetting = new bZ((xr)this, N9.N((int[])new int[]{(int)HoleESP.a("o", (int)9241, (long)(0x7D8E3DAB58F95673L ^ l)), (int)HoleESP.a("o", (int)17267, (long)(0x3090830F8A7A310BL ^ l)), (int)HoleESP.a("o", (int)6877, (long)(0x393567AAE3E0E8B4L ^ l)), (int)HoleESP.a("o", (int)24171, (long)(0x2DE6B7694BCAC1EL ^ l))}));
                    this.modeEntry = new ri(this.selectSetting, N9.N((int[])new int[]{(int)HoleESP.a("o", (int)8579, (long)(0x2AF17C67F1C5D3EDL ^ l)), (int)HoleESP.a("o", (int)17267, (long)(0x3090830F8A7A310BL ^ l)), (int)HoleESP.a("o", (int)16468, (long)(0x61F45DACA61B233L ^ l)), (int)HoleESP.a("o", (int)24171, (long)(0x2DE6B7694BCAC1EL ^ l)), (int)HoleESP.a("o", (int)5377, (long)(0x1753C9298F7BE762L ^ l))}));
                    this.modeEntry2 = new ri(this.selectSetting, N9.N((int[])new int[]{(int)HoleESP.a("o", (int)16011, (long)(0x3C9D4502A8F0CCEFL ^ l)), (int)HoleESP.a("o", (int)13717, (long)(0x59671C0599A3C7F9L ^ l)), (int)HoleESP.a("o", (int)6877, (long)(0x393567AAE3E0E8B4L ^ l)), (int)HoleESP.a("o", (int)24171, (long)(0x2DE6B7694BCAC1EL ^ l))}));
                    this.sliderSetting = new bN((xr)this, N9.N((int[])new int[]{(int)HoleESP.a("o", (int)18293, (long)(0x3DE17762B758B527L ^ l)), (int)HoleESP.a("o", (int)13717, (long)(0x59671C0599A3C7F9L ^ l)), (int)HoleESP.a("o", (int)26897, (long)(0xF6DBDF311EA9B4CL ^ l)), (int)HoleESP.a("o", (int)15138, (long)(0x632577E51BE0C979L ^ l)), (int)HoleESP.a("o", (int)24171, (long)(0x2DE6B7694BCAC1EL ^ l))})).N(0.5).j(3.0).B(25.0).F(5.0).P(d);
                    int[] nArray = new int[HoleESP.a("o", (int)19750, (long)(0xB7A4A57B675BF4DL ^ l))];
                    nArray[0] = (int)HoleESP.a("o", (int)18293, (long)(0x3DE17762B758B527L ^ l));
                    nArray[1] = (int)HoleESP.a("o", (int)13717, (long)(0x59671C0599A3C7F9L ^ l));
                    nArray[2] = (int)HoleESP.a("o", (int)26897, (long)(0xF6DBDF311EA9B4CL ^ l));
                    nArray[3] = (int)HoleESP.a("o", (int)15138, (long)(0x632577E51BE0C979L ^ l));
                    nArray[4] = (int)HoleESP.a("o", (int)24171, (long)(0x2DE6B7694BCAC1EL ^ l));
                    nArray[5] = (int)HoleESP.a("o", (int)31734, (long)(0xBFD39EE5C1189AEL ^ l));
                    nArray[HoleESP.a("o", (int)17909, (long)(0x137850B3F058379AL ^ l))] = (int)HoleESP.a("o", (int)30071, (long)(0x6E1FED6779F6071FL ^ l));
                    this.sliderSetting2 = new bN((xr)this, N9.N((int[])nArray)).N(0.5).j(0.0).B(16.0).F(3.0).P(d);
                    int[] nArray2 = new int[HoleESP.a("o", (int)19750, (long)(0xB7A4A57B675BF4DL ^ l))];
                    nArray2[0] = (int)HoleESP.a("o", (int)990, (long)(0x60E64769273C71A9L ^ l));
                    nArray2[1] = (int)HoleESP.a("o", (int)21705, (long)(0x52FB4476F99526B7L ^ l));
                    nArray2[2] = (int)HoleESP.a("o", (int)4085, (long)(0x3462E54E7DF8FD86L ^ l));
                    nArray2[3] = (int)HoleESP.a("o", (int)25172, (long)(0x22C06A807FF59035L ^ l));
                    nArray2[4] = (int)HoleESP.a("o", (int)12988, (long)(0x4565D804A74440E6L ^ l));
                    nArray2[5] = (int)HoleESP.a("o", (int)26897, (long)(0xF6DBDF311EA9B4CL ^ l));
                    nArray2[HoleESP.a("o", (int)17909, (long)(0x137850B3F058379AL ^ l))] = (int)HoleESP.a("o", (int)24171, (long)(0x2DE6B7694BCAC1EL ^ l));
                    this.modeSetting = (AQ)new AQ((xr)this, N9.N((int[])nArray2)).A((Object)true);
                    this.sliderSetting3 = new bN((xr)this, N9.N((int[])new int[]{(int)HoleESP.a("o", (int)2403, (long)(0x3047064F802BFB13L ^ l)), (int)HoleESP.a("o", (int)12988, (long)(0x4565D804A74440E6L ^ l)), (int)HoleESP.a("o", (int)23537, (long)(0x36F39E26387929ADL ^ l)), (int)HoleESP.a("o", (int)24171, (long)(0x2DE6B7694BCAC1EL ^ l))})).N(0.01).j(-1.0).B(1.0).F(1.0);
                    int[] nArray3 = new int[HoleESP.a("o", (int)23853, (long)(0xD6F2071EB8C2F4BL ^ l))];
                    nArray3[0] = (int)HoleESP.a("o", (int)28082, (long)(0x2904339E17009FD0L ^ l));
                    nArray3[1] = (int)HoleESP.a("o", (int)15138, (long)(0x632577E51BE0C979L ^ l));
                    nArray3[2] = (int)HoleESP.a("o", (int)26897, (long)(0xF6DBDF311EA9B4CL ^ l));
                    nArray3[3] = (int)HoleESP.a("o", (int)17267, (long)(0x3090830F8A7A310BL ^ l));
                    nArray3[4] = (int)HoleESP.a("o", (int)6154, (long)(0x691D534BBEE7EA70L ^ l));
                    nArray3[5] = (int)HoleESP.a("o", (int)24171, (long)(0x2DE6B7694BCAC1EL ^ l));
                    nArray3[HoleESP.a("o", (int)17909, (long)(0x137850B3F058379AL ^ l))] = (int)HoleESP.a("o", (int)31734, (long)(0xBFD39EE5C1189AEL ^ l));
                    nArray3[HoleESP.a("o", (int)19750, (long)(0xB7A4A57B675BF4DL ^ l))] = (int)HoleESP.a("o", (int)2403, (long)(0x3047064F802BFB13L ^ l));
                    nArray3[HoleESP.a("o", (int)6545, (long)(0x357C0E77AC366BC2L ^ l))] = (int)HoleESP.a("o", (int)24171, (long)(0x2DE6B7694BCAC1EL ^ l));
                    nArray3[HoleESP.a("o", (int)22896, (long)(0x47B24E5FD4582B34L ^ l))] = (int)HoleESP.a("o", (int)25172, (long)(0x22C06A807FF59035L ^ l));
                    nArray3[HoleESP.a("o", (int)1118, (long)(0x3F785325A1457607L ^ l))] = (int)HoleESP.a("o", (int)8822, (long)(0x43B78636995B5009L ^ l));
                    this.modeSetting2 = (AQ)new AQ((xr)this, N9.N((int[])nArray3)).A((Object)false);
                    int[] nArray4 = new int[HoleESP.a("o", (int)6545, (long)(0x357C0E77AC366BC2L ^ l))];
                    nArray4[0] = (int)HoleESP.a("o", (int)990, (long)(0x60E64769273C71A9L ^ l));
                    nArray4[1] = (int)HoleESP.a("o", (int)12836, (long)(0xC5C1668ED5A4071L ^ l));
                    nArray4[2] = (int)HoleESP.a("o", (int)5377, (long)(0x1753C9298F7BE762L ^ l));
                    nArray4[3] = (int)HoleESP.a("o", (int)12988, (long)(0x4565D804A74440E6L ^ l));
                    nArray4[4] = (int)HoleESP.a("o", (int)6877, (long)(0x393567AAE3E0E8B4L ^ l));
                    nArray4[5] = (int)HoleESP.a("o", (int)12988, (long)(0x4565D804A74440E6L ^ l));
                    nArray4[HoleESP.a("o", (int)17909, (long)(0x137850B3F058379AL ^ l))] = (int)HoleESP.a("o", (int)13717, (long)(0x59671C0599A3C7F9L ^ l));
                    nArray4[HoleESP.a("o", (int)19750, (long)(0xB7A4A57B675BF4DL ^ l))] = (int)HoleESP.a("o", (int)26897, (long)(0xF6DBDF311EA9B4CL ^ l));
                    this.modeSetting3 = (AQ)new AQ((xr)this, N9.N((int[])nArray4)).A((Object)true);
                    int[] nArray5 = new int[HoleESP.a("o", (int)25598, (long)(0x511380D8171B11AEL ^ l))];
                    nArray5[0] = (int)HoleESP.a("o", (int)990, (long)(0x60E64769273C71A9L ^ l));
                    nArray5[1] = (int)HoleESP.a("o", (int)12836, (long)(0xC5C1668ED5A4071L ^ l));
                    nArray5[2] = (int)HoleESP.a("o", (int)5377, (long)(0x1753C9298F7BE762L ^ l));
                    nArray5[3] = (int)HoleESP.a("o", (int)12988, (long)(0x4565D804A74440E6L ^ l));
                    nArray5[4] = (int)HoleESP.a("o", (int)6877, (long)(0x393567AAE3E0E8B4L ^ l));
                    nArray5[5] = (int)HoleESP.a("o", (int)12988, (long)(0x4565D804A74440E6L ^ l));
                    nArray5[HoleESP.a("o", (int)17909, (long)(0x137850B3F058379AL ^ l))] = (int)HoleESP.a("o", (int)13717, (long)(0x59671C0599A3C7F9L ^ l));
                    nArray5[HoleESP.a("o", (int)19750, (long)(0xB7A4A57B675BF4DL ^ l))] = (int)HoleESP.a("o", (int)26897, (long)(0xF6DBDF311EA9B4CL ^ l));
                    nArray5[HoleESP.a("o", (int)6545, (long)(0x357C0E77AC366BC2L ^ l))] = (int)HoleESP.a("o", (int)22164, (long)(0x49748F93EBF3A4C0L ^ l));
                    nArray5[HoleESP.a("o", (int)22896, (long)(0x47B24E5FD4582B34L ^ l))] = (int)HoleESP.a("o", (int)8579, (long)(0x2AF17C67F1C5D3EDL ^ l));
                    nArray5[HoleESP.a("o", (int)1118, (long)(0x3F785325A1457607L ^ l))] = (int)HoleESP.a("o", (int)24171, (long)(0x2DE6B7694BCAC1EL ^ l));
                    nArray5[HoleESP.a("o", (int)23853, (long)(0xD6F2071EB8C2F4BL ^ l))] = (int)HoleESP.a("o", (int)6877, (long)(0x393567AAE3E0E8B4L ^ l));
                    nArray5[HoleESP.a("o", (int)25226, (long)(0x72835F58818F10F8L ^ l))] = (int)HoleESP.a("o", (int)6154, (long)(0x691D534BBEE7EA70L ^ l));
                    nArray5[HoleESP.a("o", (int)2802, (long)(0xA2E948AA65BF8B5L ^ l))] = (int)HoleESP.a("o", (int)17267, (long)(0x3090830F8A7A310BL ^ l));
                    nArray5[HoleESP.a("o", (int)13173, (long)(0x129C29B56B1AC115L ^ l))] = (int)HoleESP.a("o", (int)32011, (long)(0xE88ACEB10C48F5CL ^ l));
                    nArray5[HoleESP.a("o", (int)25732, (long)(0x2CC407C4B54016E1L ^ l))] = (int)HoleESP.a("o", (int)14909, (long)(0x11227ACF30C6C841L ^ l));
                    this.modeSetting4 = (AQ)new AQ((xr)this, N9.N((int[])nArray5)).A((Object)true);
                    int[] nArray6 = new int[HoleESP.a("o", (int)17909, (long)(0x137850B3F058379AL ^ l))];
                    nArray6[0] = (int)HoleESP.a("o", (int)28351, (long)(0x48082C2B2B6C1CD2L ^ l));
                    nArray6[1] = (int)HoleESP.a("o", (int)17267, (long)(0x3090830F8A7A310BL ^ l));
                    nArray6[2] = (int)HoleESP.a("o", (int)21705, (long)(0x52FB4476F99526B7L ^ l));
                    nArray6[3] = (int)HoleESP.a("o", (int)12836, (long)(0xC5C1668ED5A4071L ^ l));
                    nArray6[4] = (int)HoleESP.a("o", (int)25172, (long)(0x22C06A807FF59035L ^ l));
                    nArray6[5] = (int)HoleESP.a("o", (int)24171, (long)(0x2DE6B7694BCAC1EL ^ l));
                    this.modeSetting5 = (AQ)new AQ((xr)this, N9.N((int[])nArray6)).A((Object)false);
                    this.modeSetting6 = (AQ)new AQ((xr)this, N9.N((int[])new int[]{(int)HoleESP.a("o", (int)11365, (long)(0x5D1822A182E2DE3AL ^ l)), (int)HoleESP.a("o", (int)21705, (long)(0x52FB4476F99526B7L ^ l)), (int)HoleESP.a("o", (int)13717, (long)(0x59671C0599A3C7F9L ^ l)), (int)HoleESP.a("o", (int)6877, (long)(0x393567AAE3E0E8B4L ^ l))})).A((Object)false);
                    CallSite callSite = HoleESP.c("\u00e5", (long)6431636223072115180L, (long)l);
                    try {
                        try {
                            this.modeSetting7 = (AQ)new AQ((xr)this, N9.N((int[])new int[]{(int)HoleESP.a("o", (int)19009, (long)(0x59016023E76DB83CL ^ l)), (int)HoleESP.a("o", (int)17267, (long)(0x3090830F8A7A310BL ^ l)), (int)HoleESP.a("o", (int)12988, (long)(0x4565D804A74440E6L ^ l)), (int)HoleESP.a("o", (int)6877, (long)(0x393567AAE3E0E8B4L ^ l))})).A((Object)false);
                            int[] nArray7 = new int[HoleESP.a("o", (int)22896, (long)(0x47B24E5FD4582B34L ^ l))];
                            nArray7[0] = (int)HoleESP.a("o", (int)28351, (long)(0x48082C2B2B6C1CD2L ^ l));
                            nArray7[1] = (int)HoleESP.a("o", (int)24171, (long)(0x2DE6B7694BCAC1EL ^ l));
                            nArray7[2] = (int)HoleESP.a("o", (int)24171, (long)(0x2DE6B7694BCAC1EL ^ l));
                            nArray7[3] = (int)HoleESP.a("o", (int)2336, (long)(0x7EC4AF8CD17A7B5BL ^ l));
                            nArray7[4] = (int)HoleESP.a("o", (int)5377, (long)(0x1753C9298F7BE762L ^ l));
                            nArray7[5] = (int)HoleESP.a("o", (int)25172, (long)(0x22C06A807FF59035L ^ l));
                            nArray7[HoleESP.a("o", (int)17909, (long)(0x137850B3F058379AL ^ l))] = (int)HoleESP.a("o", (int)13717, (long)(0x59671C0599A3C7F9L ^ l));
                            nArray7[HoleESP.a("o", (int)19750, (long)(0xB7A4A57B675BF4DL ^ l))] = (int)HoleESP.a("o", (int)4085, (long)(0x3462E54E7DF8FD86L ^ l));
                            nArray7[HoleESP.a("o", (int)6545, (long)(0x357C0E77AC366BC2L ^ l))] = (int)HoleESP.a("o", (int)24171, (long)(0x2DE6B7694BCAC1EL ^ l));
                            this.modeSetting8 = (AQ)new AQ((xr)this, N9.N((int[])nArray7)).A((Object)false);
                            int[] nArray8 = new int[HoleESP.a("o", (int)13173, (long)(0x129C29B56B1AC115L ^ l))];
                            nArray8[0] = (int)HoleESP.a("o", (int)990, (long)(0x60E64769273C71A9L ^ l));
                            nArray8[1] = (int)HoleESP.a("o", (int)12836, (long)(0xC5C1668ED5A4071L ^ l));
                            nArray8[2] = (int)HoleESP.a("o", (int)5377, (long)(0x1753C9298F7BE762L ^ l));
                            nArray8[3] = (int)HoleESP.a("o", (int)12988, (long)(0x4565D804A74440E6L ^ l));
                            nArray8[4] = (int)HoleESP.a("o", (int)6877, (long)(0x393567AAE3E0E8B4L ^ l));
                            nArray8[5] = (int)HoleESP.a("o", (int)12988, (long)(0x4565D804A74440E6L ^ l));
                            nArray8[HoleESP.a("o", (int)17909, (long)(0x137850B3F058379AL ^ l))] = (int)HoleESP.a("o", (int)13717, (long)(0x59671C0599A3C7F9L ^ l));
                            nArray8[HoleESP.a("o", (int)19750, (long)(0xB7A4A57B675BF4DL ^ l))] = (int)HoleESP.a("o", (int)26897, (long)(0xF6DBDF311EA9B4CL ^ l));
                            nArray8[HoleESP.a("o", (int)6545, (long)(0x357C0E77AC366BC2L ^ l))] = (int)HoleESP.a("o", (int)31734, (long)(0xBFD39EE5C1189AEL ^ l));
                            nArray8[HoleESP.a("o", (int)22896, (long)(0x47B24E5FD4582B34L ^ l))] = (int)HoleESP.a("o", (int)2458, (long)(0x6E9D78B8D8637BCBL ^ l));
                            nArray8[HoleESP.a("o", (int)1118, (long)(0x3F785325A1457607L ^ l))] = (int)HoleESP.a("o", (int)17267, (long)(0x3090830F8A7A310BL ^ l));
                            nArray8[HoleESP.a("o", (int)23853, (long)(0xD6F2071EB8C2F4BL ^ l))] = (int)HoleESP.a("o", (int)25172, (long)(0x22C06A807FF59035L ^ l));
                            nArray8[HoleESP.a("o", (int)25226, (long)(0x72835F58818F10F8L ^ l))] = (int)HoleESP.a("o", (int)17267, (long)(0x3090830F8A7A310BL ^ l));
                            nArray8[HoleESP.a("o", (int)2802, (long)(0xA2E948AA65BF8B5L ^ l))] = (int)HoleESP.a("o", (int)6154, (long)(0x691D534BBEE7EA70L ^ l));
                            this.colorSetting = (AG)new AG((xr)this, N9.N((int[])nArray8)).w(od.Z((float)255.0f, (float)0.0f, (float)0.0f, (float)80.0f)).P(() -> ((AQ)this.modeSetting3).f());
                            int[] nArray9 = new int[HoleESP.a("o", (int)9555, (long)(0x1C9FFBE8576E5727L ^ l))];
                            nArray9[0] = (int)HoleESP.a("o", (int)990, (long)(0x60E64769273C71A9L ^ l));
                            nArray9[1] = (int)HoleESP.a("o", (int)12836, (long)(0xC5C1668ED5A4071L ^ l));
                            nArray9[2] = (int)HoleESP.a("o", (int)5377, (long)(0x1753C9298F7BE762L ^ l));
                            nArray9[3] = (int)HoleESP.a("o", (int)12988, (long)(0x4565D804A74440E6L ^ l));
                            nArray9[4] = (int)HoleESP.a("o", (int)6877, (long)(0x393567AAE3E0E8B4L ^ l));
                            nArray9[5] = (int)HoleESP.a("o", (int)12988, (long)(0x4565D804A74440E6L ^ l));
                            nArray9[HoleESP.a("o", (int)17909, (long)(0x137850B3F058379AL ^ l))] = (int)HoleESP.a("o", (int)13717, (long)(0x59671C0599A3C7F9L ^ l));
                            nArray9[HoleESP.a("o", (int)19750, (long)(0xB7A4A57B675BF4DL ^ l))] = (int)HoleESP.a("o", (int)26897, (long)(0xF6DBDF311EA9B4CL ^ l));
                            nArray9[HoleESP.a("o", (int)6545, (long)(0x357C0E77AC366BC2L ^ l))] = (int)HoleESP.a("o", (int)22164, (long)(0x49748F93EBF3A4C0L ^ l));
                            nArray9[HoleESP.a("o", (int)22896, (long)(0x47B24E5FD4582B34L ^ l))] = (int)HoleESP.a("o", (int)8579, (long)(0x2AF17C67F1C5D3EDL ^ l));
                            nArray9[HoleESP.a("o", (int)1118, (long)(0x3F785325A1457607L ^ l))] = (int)HoleESP.a("o", (int)24171, (long)(0x2DE6B7694BCAC1EL ^ l));
                            nArray9[HoleESP.a("o", (int)23853, (long)(0xD6F2071EB8C2F4BL ^ l))] = (int)HoleESP.a("o", (int)6877, (long)(0x393567AAE3E0E8B4L ^ l));
                            nArray9[HoleESP.a("o", (int)25226, (long)(0x72835F58818F10F8L ^ l))] = (int)HoleESP.a("o", (int)6154, (long)(0x691D534BBEE7EA70L ^ l));
                            nArray9[HoleESP.a("o", (int)2802, (long)(0xA2E948AA65BF8B5L ^ l))] = (int)HoleESP.a("o", (int)17267, (long)(0x3090830F8A7A310BL ^ l));
                            nArray9[HoleESP.a("o", (int)13173, (long)(0x129C29B56B1AC115L ^ l))] = (int)HoleESP.a("o", (int)32011, (long)(0xE88ACEB10C48F5CL ^ l));
                            nArray9[HoleESP.a("o", (int)25732, (long)(0x2CC407C4B54016E1L ^ l))] = (int)HoleESP.a("o", (int)14909, (long)(0x11227ACF30C6C841L ^ l));
                            nArray9[HoleESP.a("o", (int)25598, (long)(0x511380D8171B11AEL ^ l))] = (int)HoleESP.a("o", (int)31734, (long)(0xBFD39EE5C1189AEL ^ l));
                            nArray9[HoleESP.a("o", (int)5226, (long)(0x38BBDEB3940CE63CL ^ l))] = (int)HoleESP.a("o", (int)2458, (long)(0x6E9D78B8D8637BCBL ^ l));
                            nArray9[HoleESP.a("o", (int)16023, (long)(0x16A089353BCBCCE1L ^ l))] = (int)HoleESP.a("o", (int)17267, (long)(0x3090830F8A7A310BL ^ l));
                            nArray9[HoleESP.a("o", (int)19899, (long)(0xE7EB3AE11E43FFEL ^ l))] = (int)HoleESP.a("o", (int)25172, (long)(0x22C06A807FF59035L ^ l));
                            nArray9[HoleESP.a("o", (int)7029, (long)(0x4C50EC416366690CL ^ l))] = (int)HoleESP.a("o", (int)17267, (long)(0x3090830F8A7A310BL ^ l));
                            nArray9[HoleESP.a("o", (int)1996, (long)(0x51CAA089533EF5BDL ^ l))] = (int)HoleESP.a("o", (int)6154, (long)(0x691D534BBEE7EA70L ^ l));
                            this.colorSetting2 = (AG)new AG((xr)this, N9.N((int[])nArray9)).w(od.Z((float)255.0f, (float)255.0f, (float)0.0f, (float)80.0f)).P(() -> ((AQ)this.modeSetting4).f());
                            int[] nArray10 = new int[HoleESP.a("o", (int)2802, (long)(0xA2E948AA65BF8B5L ^ l))];
                            nArray10[0] = (int)HoleESP.a("o", (int)8579, (long)(0x2AF17C67F1C5D3EDL ^ l));
                            nArray10[1] = (int)HoleESP.a("o", (int)24171, (long)(0x2DE6B7694BCAC1EL ^ l));
                            nArray10[2] = (int)HoleESP.a("o", (int)6877, (long)(0x393567AAE3E0E8B4L ^ l));
                            nArray10[3] = (int)HoleESP.a("o", (int)6154, (long)(0x691D534BBEE7EA70L ^ l));
                            nArray10[4] = (int)HoleESP.a("o", (int)17267, (long)(0x3090830F8A7A310BL ^ l));
                            nArray10[5] = (int)HoleESP.a("o", (int)32011, (long)(0xE88ACEB10C48F5CL ^ l));
                            nArray10[HoleESP.a("o", (int)17909, (long)(0x137850B3F058379AL ^ l))] = (int)HoleESP.a("o", (int)14909, (long)(0x11227ACF30C6C841L ^ l));
                            nArray10[HoleESP.a("o", (int)19750, (long)(0xB7A4A57B675BF4DL ^ l))] = (int)HoleESP.a("o", (int)31734, (long)(0xBFD39EE5C1189AEL ^ l));
                            nArray10[HoleESP.a("o", (int)6545, (long)(0x357C0E77AC366BC2L ^ l))] = (int)HoleESP.a("o", (int)2458, (long)(0x6E9D78B8D8637BCBL ^ l));
                            nArray10[HoleESP.a("o", (int)22896, (long)(0x47B24E5FD4582B34L ^ l))] = (int)HoleESP.a("o", (int)17267, (long)(0x3090830F8A7A310BL ^ l));
                            nArray10[HoleESP.a("o", (int)1118, (long)(0x3F785325A1457607L ^ l))] = (int)HoleESP.a("o", (int)25172, (long)(0x22C06A807FF59035L ^ l));
                            nArray10[HoleESP.a("o", (int)23853, (long)(0xD6F2071EB8C2F4BL ^ l))] = (int)HoleESP.a("o", (int)17267, (long)(0x3090830F8A7A310BL ^ l));
                            nArray10[HoleESP.a("o", (int)25226, (long)(0x72835F58818F10F8L ^ l))] = (int)HoleESP.a("o", (int)6154, (long)(0x691D534BBEE7EA70L ^ l));
                            this.colorSetting3 = new AG((xr)this, N9.N((int[])nArray10)).w(od.Z((float)0.0f, (float)255.0f, (float)0.0f, (float)80.0f));
                            int[] nArray11 = new int[HoleESP.a("o", (int)1118, (long)(0x3F785325A1457607L ^ l))];
                            nArray11[0] = (int)HoleESP.a("o", (int)19009, (long)(0x59016023E76DB83CL ^ l));
                            nArray11[1] = (int)HoleESP.a("o", (int)17267, (long)(0x3090830F8A7A310BL ^ l));
                            nArray11[2] = (int)HoleESP.a("o", (int)12988, (long)(0x4565D804A74440E6L ^ l));
                            nArray11[3] = (int)HoleESP.a("o", (int)6877, (long)(0x393567AAE3E0E8B4L ^ l));
                            nArray11[4] = (int)HoleESP.a("o", (int)31734, (long)(0xBFD39EE5C1189AEL ^ l));
                            nArray11[5] = (int)HoleESP.a("o", (int)2458, (long)(0x6E9D78B8D8637BCBL ^ l));
                            nArray11[HoleESP.a("o", (int)17909, (long)(0x137850B3F058379AL ^ l))] = (int)HoleESP.a("o", (int)17267, (long)(0x3090830F8A7A310BL ^ l));
                            nArray11[HoleESP.a("o", (int)19750, (long)(0xB7A4A57B675BF4DL ^ l))] = (int)HoleESP.a("o", (int)25172, (long)(0x22C06A807FF59035L ^ l));
                            nArray11[HoleESP.a("o", (int)6545, (long)(0x357C0E77AC366BC2L ^ l))] = (int)HoleESP.a("o", (int)17267, (long)(0x3090830F8A7A310BL ^ l));
                            nArray11[HoleESP.a("o", (int)22896, (long)(0x47B24E5FD4582B34L ^ l))] = (int)HoleESP.a("o", (int)6154, (long)(0x691D534BBEE7EA70L ^ l));
                            this.colorSetting4 = (AG)new AG((xr)this, N9.N((int[])nArray11)).w(od.Z((float)255.0f, (float)0.0f, (float)0.0f, (float)140.0f)).P(() -> ((AQ)this.modeSetting7).f());
                            this.D = new vs(new zJ());
                            this.A = new RS();
                            this.S = new HashMap<B5, Pz>();
                            if (callSite != null) break block4;
                            if (HoleESP.c("\u00e5", (long)6431486350135199473L, (long)l) == false) break block5;
                        }
                        catch (MatchException matchException) {
                            throw HoleESP.c("\u00e5", (Object)matchException, (long)6431607154153124377L, (long)l);
                        }
                        bl = false;
                        break block6;
                    }
                    catch (MatchException matchException) {
                        throw HoleESP.c("\u00e5", (Object)matchException, (long)6431607154153124377L, (long)l);
                    }
                }
                bl = true;
            }
            HoleESP.c("\u00e5", (boolean)bl, (long)6431560671139010139L, (long)l);
        }
    }

    public void W() {
        super.W();
        this.S.clear();
        this.D.P();
    }

    @EventHandler
    public void D(Y5 param1) {
        block7: {
            block8: {
                local2_2 = HoleESP.b ^ 37050935330612L;
                local4_3 = HoleESP.c("\u00e5", (long)-172620359402242761L, (long)local2_2);
                try {
                    try {
                        v0 = this;
                        if (local4_3 == null) break block7;
                        if (v0.k()) break block8;
                    }
                    catch (MatchException v1) {
                        throw HoleESP.c("\u00e5", (Object)v1, (long)-172595827531589950L, (long)local2_2);
                    }
                    this.S.clear();
                    this.D.P();
                    return;
                }
                catch (MatchException v2) {
                    throw HoleESP.c("\u00e5", (Object)v2, (long)-172595827531589950L, (long)local2_2);
                }
            }
            this.D.x((long)HoleESP.b("o", (int)14314, (long)(5220736880354086096L ^ local2_2)), new fA(((Double)this.sliderSetting.f()).doubleValue(), ((Double)this.sliderSetting2.f()).doubleValue(), ((Boolean)this.modeSetting5.f()).booleanValue(), ((Boolean)this.modeSetting6.f()).booleanValue(), ((Boolean)this.modeSetting7.f()).booleanValue(), ((Boolean)this.modeSetting8.f()).booleanValue()));
            v0 = this;
        }
        local5_4 = v0.S.values().iterator();
        while (local5_4.hasNext()) {
            v3    = local5_4.next();
            if (local4_3 != null) {
                local6_5 = v3   ;
                local6_5.N(new Object[]{false});
                if (local4_3 != null) continue;
            }
            ;
        }
        for (Pz v3 : this.D.f()) 

        {
            local6_5 = (B5)v3   ;
            this.S.computeIfAbsent((B5)local6_5, (Function<B5, Pz>)null).N(new Object[]{true});
            if (local4_3 != null) continue;
        }
    }

    @Nullable
    public oD f(cC var1) {
        try {
            if (var1 == cC.A) {
                return oD.R;
            }
        } catch (MatchException var2) {
            throw a(var2);
        }

        return null;
    }

    public void x(cC param1, J param2, Dw param3) {
        List list;
        block20: {
            HoleESP u1;
            CallSite callSite;
            long l;
            long l2;
            block18: {
                block19: {
                    mx mx2;
                    block17: {
                        l2 = b ^ 0x532C54A88348L;
                        l = l2 ^ 0x32C57175389EL;
                        callSite = HoleESP.c("\u00e5", (long)-5051129839140308661L, (long)l2);
                        try {
                            try {
                                try {
                                    if (!this.k()) return;
                                    mx2 = an.L;
                                    if (callSite == null) break block17;
                                }
                                catch (MatchException matchException) {
                                    throw HoleESP.c("\u00e5", (Object)matchException, (long)-5051170038934039874L, (long)l2);
                                }
                                if (mx2.B() == null) return;
                            }
                            catch (MatchException matchException) {
                                throw HoleESP.c("\u00e5", (Object)matchException, (long)-5051170038934039874L, (long)l2);
                            }
                            mx2 = an.L;
                        }
                        catch (MatchException matchException) {
                            throw HoleESP.c("\u00e5", (Object)matchException, (long)-5051170038934039874L, (long)l2);
                        }
                    }
                    try {
                        if (mx2.Q() == null) {
                            return;
                        }
                    }
                    catch (MatchException matchException) {
                        throw HoleESP.c("\u00e5", (Object)matchException, (long)-5051170038934039874L, (long)l2);
                    }
                    try {
                        try {
                            u1 = this;
                            if (callSite == null) break block18;
                            if (!u1.S.isEmpty()) break block19;
                            return;
                        }
                        catch (MatchException matchException) {
                            throw HoleESP.c("\u00e5", (Object)matchException, (long)-5051170038934039874L, (long)l2);
                        }
                    }
                    catch (MatchException matchException) {
                        throw HoleESP.c("\u00e5", (Object)matchException, (long)-5051170038934039874L, (long)l2);
                    }
                }
                u1 = this;
            }
            Object[] objectArray = new Object[1];
            objectArray[0] = l;
            list = u1.F(objectArray);
            try {
                try {
                    if (callSite == null) return;
                    if (!list.isEmpty()) break block20;
                    return;
                }
                catch (MatchException matchException) {
                    throw HoleESP.c("\u00e5", (Object)matchException, (long)-5051170038934039874L, (long)l2);
                }
            }
            catch (MatchException matchException) {
                throw HoleESP.c("\u00e5", (Object)matchException, (long)-5051170038934039874L, (long)l2);
            }
        }
        this.A.u(list, this.modeEntry.P(), ((Boolean)this.modeSetting.f()).booleanValue());
    }

    private List F(Object[] param1) {
        long l = (Long)objectArray[0];
        long l2 = l = b ^ l;
        long l3 = l2 ^ 0x15DD811202ABL;
        long l4 = l2 ^ 0x7888F598A030L;
        long l5 = l2 ^ 0x3D318C7ED02CL;
        ArrayList arrayList = new ArrayList();
        Iterator<Pz> iterator = this.S.values().iterator();
        Object[] objectArray2 = HoleESP.c("\u00e5", (long)-4912153758696834183L, (long)l);
        block12: while (true) {
            Iterator<Pz> iterator2 = iterator;
            while (iterator2.hasNext()) {
                block18: {
                    float f;
                    float f2;
                    Pz pz;
                    block19: {
                        block17: {
                            Object[] objectArray3;
                            Pz pz2;
                            block14: {
                                block15: {
                                    block16: {
                                        pz = iterator.next();
                                        Object[] objectArray4 = new Object[2];
                                        objectArray4[1] = pz;
                                        objectArray4[0] = l4;
                                        boolean bl = this.modeSetting3(objectArray4);
                                        Object[] objectArray5 = new Object[2];
                                        objectArray5[1] = l5;
                                        objectArray5[0] = bl;
                                        f2 = pz.o(objectArray5);
                                        try {
                                            try {
                                                try {
                                                    pz2 = pz;
                                                    objectArray3 = objectArray2;
                                                    if (l < 0L) break block14;
                                                    if (objectArray3 == null) break block15;
                                                    if (pz2.A(new Object[0])) break block16;
                                                }
                                                catch (MatchException matchException) {
                                                    throw HoleESP.c("\u00e5", (Object)matchException, (long)-4912040029144903540L, (long)l);
                                                }
                                                if (f2 != 0.0f) break block16;
                                            }
                                            catch (MatchException matchException) {
                                                throw HoleESP.c("\u00e5", (Object)matchException, (long)-4912040029144903540L, (long)l);
                                            }
                                            iterator2 = iterator;
                                            if (-5842108458001602590L > l) continue;
                                            iterator2.remove();
                                            pz.G.n();
                                            if (objectArray2 != null) continue block12;
                                        }
                                        catch (MatchException matchException) {
                                            throw HoleESP.c("\u00e5", (Object)matchException, (long)-4912040029144903540L, (long)l);
                                        }
                                    }
                                    pz2 = pz;
                                }
                                objectArray3 = new Object[]{};
                            }
                            mz mz2 = pz2.a(objectArray3);
                            try {
                                float f3 = f2 - 0.0f;
                                f = f3 == 0.0f ? 0 : (f3 > 0.0f ? 1 : -1);
                                if (1L >= l || objectArray2 == null) break block17;
                                if (f == false) continue block12;
                            }
                            catch (MatchException matchException) {
                                throw HoleESP.c("\u00e5", (Object)matchException, (long)-4912040029144903540L, (long)l);
                            }
                            f = (float)ia.N().R().O().y(mz2.l - 0.5, mz2.W - 0.5, mz2.T - 0.5, mz2.l + 0.5, mz2.W + 0.5, mz2.T + 0.5);
                        }
                        try {
                            try {
                                if (objectArray2 == null) break block18;
                                if (f != false) break block19;
                            }
                            catch (MatchException matchException) {
                                throw HoleESP.c("\u00e5", (Object)matchException, (long)-4912040029144903540L, (long)l);
                            }
                            if (objectArray2 != null) continue block12;
                        }
                        catch (MatchException matchException) {
                            throw HoleESP.c("\u00e5", (Object)matchException, (long)-4912040029144903540L, (long)l);
                        }
                    }
                    Object[] objectArray6 = new Object[1];
                    objectArray6[0] = (double)((Double)this.sliderSetting3.f());
                    Object[] objectArray7 = new Object[2];
                    objectArray7[1] = l3;
                    objectArray7[0] = pz;
                    f = (float)arrayList.add(new ij(pz.L(objectArray6), this.modeSetting4(objectArray7), f2));
                }
                if (objectArray2 != null) continue block12;
            }
            if (1L < l) break;
        }
        return arrayList;
    }

    private boolean s(Object[] param1) {
         

















        throw new IllegalStateException("Decompilation failed");
    }

    private pD c(Object[] param1) {
        block14: {
            block15: {
                block12: {
                    block13: {
                        local3_2 = (Long)local1_1[1];
                        local2_3 = (Pz)local1_1[0];
                        v0 = local3_2 = HoleESP.b ^ local3_2;
                        local5_4 = v0 ^ 21527013632282L;
                        local7_5 = v0 ^ 114452115968526L;
                        local9_6 = HoleESP.c("\u00e5", (long)-8947545025088240770L, (long)local3_2);
                        try {
                            try {
                                v1 = local2_3;
                                if (local9_6 == null) break block12;
                                if (v1.M(new Object[0]) != yC.e) break block13;
                            }
                            catch (MatchException v2) {
                                throw HoleESP.c("\u00e5", (Object)v2, (long)-8947662330819598197L, (long)local3_2);
                            }
                            return this.colorSetting4.C();
                        }
                        catch (MatchException v3) {
                            throw HoleESP.c("\u00e5", (Object)v3, (long)-8947662330819598197L, (long)local3_2);
                        }
                    }
                    v1 = local2_3;
                }
                try {
                    try {
                        v4 = local9_6;
                        if (local3_2 >= -1400645787435889898L) {
                            if (v4 == null) break block14;
                            v5 = new Object[1];
                            v5[0] = local7_5;
                            if (!v1.r(v5)) break block15;
                        }

                    }
                    catch (MatchException v6) {
                        throw HoleESP.c("\u00e5", (Object)v6, (long)-8947662330819598197L, (long)local3_2);
                    }
                    return this.colorSetting3.C();
                }
                catch (MatchException v7) {
                    throw HoleESP.c("\u00e5", (Object)v7, (long)-8947662330819598197L, (long)local3_2);
                }
            }
            v1 = local2_3;
        }
        try {
            v8 = new Object[1];
            v4 = v8;
            v8[0] = local5_4;

            

            if (v1.n(v4)) {
                return this.colorSetting2.C();
            }
        }
        catch (MatchException v9) {
            throw HoleESP.c("\u00e5", (Object)v9, (long)-8947662330819598197L, (long)local3_2);
        }
        return this.colorSetting.C();
    }

    private double U(Object[] var1) {
        return (Double)this.sliderSetting.f() * (Double)this.sliderSetting.f();
    }

}

 




