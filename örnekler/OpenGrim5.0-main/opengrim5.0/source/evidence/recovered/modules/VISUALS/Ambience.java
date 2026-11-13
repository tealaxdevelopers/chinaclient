 















package recovered.modules.visuals;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import org.jspecify.annotations.Nullable;

public class Ambience extends xC implements F5 {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(Ambience.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(Ambience.class, site, args); }

    private final bZ selectSetting;
    private final ri modeEntry;
    private final ri modeEntry2;
    private final AG colorSetting;
    private final AR F;
    private final AU w;
    private final bZ selectSetting2;
    private final ri modeEntry3;
    private final ri modeEntry4;
    private final bZ selectSetting3;
    private final ri modeEntry5;
    private final ri modeEntry6;
    private final ri modeEntry7;
    private final ri modeEntry8;
    private final ri modeEntry9;
    private final ri modeEntry10;
    private final ri modeEntry11;
    private final bN sliderSetting;
    private final AU X;
    private final bZ selectSetting4;
    private final ri modeEntry12;
    private final ri modeEntry13;
    private final ri modeEntry14;
    private final ri modeEntry15;
    private final AU l;
    private final bZ selectSetting5;
    private final ri modeEntry16;
    private final ri modeEntry17;
    private final ri modeEntry18;
    private final AG colorSetting2;
    private final bJ sD;
    private final bN sliderSetting2;
    private final bN sliderSetting3;
    private final AQ modeSetting;
    private final AQ modeSetting2;
    private final AU G;
    private final e2 I;
    private final List<Hz> S;
    private final jO f;
    private long R;

    public Ambience() {
        block4: {
            boolean bl;
            long l;
            block6: {
                block5: {
                    l = ab ^ 0x473429BEE81AL;
                    long l2 = l ^ 0x2E7AF997864L;
                    super(eu.B((int)Ambience.b("q", (int)19895, (long)(0x3B6CB8357B0CDA11L ^ l)), (boolean)false, (zO)zO.Z).Y(true).G((String)((Object)Ambience.a("l", (int)9564, (long)(0x2882DA5FE474FDD6L ^ l)))));
                    this.selectSetting = new bZ(N9.N((int[])new int[]{(int)Ambience.b("q", (int)26258, (long)(0x58FDBB3A607A7115L ^ l)), (int)Ambience.b("q", (int)24213, (long)(0x3B4653FB7B0BC92DL ^ l)), (int)Ambience.b("q", (int)21526, (long)(0xB3AE9BFD22943ABL ^ l)), (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l))}));
                    int[] nArray = new int[Ambience.b("q", (int)17642, (long)(0x7C2BCD07E75F5353L ^ l))];
                    nArray[0] = (int)Ambience.b("q", (int)26258, (long)(0x58FDBB3A607A7115L ^ l));
                    nArray[1] = (int)Ambience.b("q", (int)14429, (long)(0x5D2CA09EB5C7AFFAL ^ l));
                    nArray[2] = (int)Ambience.b("q", (int)3591, (long)(0x2E45B88ADEE7198EL ^ l));
                    nArray[3] = (int)Ambience.b("q", (int)7156, (long)(0x9D33D4C130F8C4AL ^ l));
                    nArray[4] = (int)Ambience.b("q", (int)19253, (long)(0x6FDF27FE91CDC86L ^ l));
                    nArray[5] = (int)Ambience.b("q", (int)17090, (long)(0x1BF0169F6BC8557DL ^ l));
                    nArray[Ambience.b("q", (int)8253, (long)(0x785E11890E23781L ^ l))] = (int)Ambience.b("q", (int)7218, (long)(0x301F7BD68FEA0B96L ^ l));
                    nArray[Ambience.b("q", (int)11812, (long)(0x639CC8DA4B4A39A2L ^ l))] = (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l));
                    nArray[Ambience.b("q", (int)12611, (long)(0x51EA6268B012A6DCL ^ l))] = (int)Ambience.b("q", (int)23497, (long)(0x72F0AD9876FACC5DL ^ l));
                    this.modeEntry = new ri(this.selectSetting, N9.N((int[])nArray));
                    this.modeEntry2 = new ri(this.selectSetting, N9.N((int[])new int[]{(int)Ambience.b("q", (int)10639, (long)(0x58601DE090983E27L ^ l)), (int)Ambience.b("q", (int)22466, (long)(0x4A3D8D9771C054L ^ l)), (int)Ambience.b("q", (int)14360, (long)(0x29BE5FACB188AF9DL ^ l)), (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l)), (int)Ambience.b("q", (int)23497, (long)(0x72F0AD9876FACC5DL ^ l))}));
                    this.colorSetting = new AG(N9.N((int[])new int[]{(int)Ambience.b("q", (int)10639, (long)(0x58601DE090983E27L ^ l)), (int)Ambience.b("q", (int)6400, (long)(0x83420C310318EBBL ^ l)), (int)Ambience.b("q", (int)7218, (long)(0x301F7BD68FEA0B96L ^ l)), (int)Ambience.b("q", (int)6400, (long)(0x83420C310318EBBL ^ l)), (int)Ambience.b("q", (int)14429, (long)(0x5D2CA09EB5C7AFFAL ^ l))})).Y(_P.y().e().z());
                    this.F = new AR(null).W();
                    int[] nArray2 = new int[Ambience.b("q", (int)17642, (long)(0x7C2BCD07E75F5353L ^ l))];
                    nArray2[0] = (int)Ambience.b("q", (int)14146, (long)(0x6A7EA99D08A620D1L ^ l));
                    nArray2[1] = (int)Ambience.b("q", (int)7156, (long)(0x9D33D4C130F8C4AL ^ l));
                    nArray2[2] = (int)Ambience.b("q", (int)14429, (long)(0x5D2CA09EB5C7AFFAL ^ l));
                    nArray2[3] = (int)Ambience.b("q", (int)29085, (long)(0x654E984988EBE638L ^ l));
                    nArray2[4] = (int)Ambience.b("q", (int)3591, (long)(0x2E45B88ADEE7198EL ^ l));
                    nArray2[5] = (int)Ambience.b("q", (int)19841, (long)(0x645D7DCBF8455A1BL ^ l));
                    nArray2[Ambience.b("q", (int)8253, (long)(0x785E11890E23781L ^ l))] = (int)Ambience.b("q", (int)7218, (long)(0x301F7BD68FEA0B96L ^ l));
                    nArray2[Ambience.b("q", (int)11812, (long)(0x639CC8DA4B4A39A2L ^ l))] = (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l));
                    nArray2[Ambience.b("q", (int)12611, (long)(0x51EA6268B012A6DCL ^ l))] = (int)Ambience.b("q", (int)23497, (long)(0x72F0AD9876FACC5DL ^ l));
                    this.w = (AU)new AU((xr)this, N9.N((int[])nArray2)).P(false).u(new AY[]{this.selectSetting, this.colorSetting, this.F});
                    this.selectSetting2 = new bZ(N9.N((int[])new int[]{(int)Ambience.b("q", (int)7900, (long)(0x3C3B14F0CC7E8971L ^ l)), (int)Ambience.b("q", (int)6400, (long)(0x83420C310318EBBL ^ l)), (int)Ambience.b("q", (int)17918, (long)(0x581427FA17DAD267L ^ l)), (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l))}));
                    int[] nArray3 = new int[Ambience.b("q", (int)11812, (long)(0x639CC8DA4B4A39A2L ^ l))];
                    nArray3[0] = (int)Ambience.b("q", (int)14146, (long)(0x6A7EA99D08A620D1L ^ l));
                    nArray3[1] = (int)Ambience.b("q", (int)14429, (long)(0x5D2CA09EB5C7AFFAL ^ l));
                    nArray3[2] = (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l));
                    nArray3[3] = (int)Ambience.b("q", (int)23497, (long)(0x72F0AD9876FACC5DL ^ l));
                    nArray3[4] = (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l));
                    nArray3[5] = (int)Ambience.b("q", (int)29085, (long)(0x654E984988EBE638L ^ l));
                    nArray3[Ambience.b("q", (int)8253, (long)(0x785E11890E23781L ^ l))] = (int)Ambience.b("q", (int)23497, (long)(0x72F0AD9876FACC5DL ^ l));
                    this.modeEntry3 = new ri(this.selectSetting2, N9.N((int[])nArray3));
                    int[] nArray4 = new int[Ambience.b("q", (int)8253, (long)(0x785E11890E23781L ^ l))];
                    nArray4[0] = (int)Ambience.b("q", (int)10639, (long)(0x58601DE090983E27L ^ l));
                    nArray4[1] = (int)Ambience.b("q", (int)22466, (long)(0x4A3D8D9771C054L ^ l));
                    nArray4[2] = (int)Ambience.b("q", (int)23497, (long)(0x72F0AD9876FACC5DL ^ l));
                    nArray4[3] = (int)Ambience.b("q", (int)29085, (long)(0x654E984988EBE638L ^ l));
                    nArray4[4] = (int)Ambience.b("q", (int)6400, (long)(0x83420C310318EBBL ^ l));
                    nArray4[5] = (int)Ambience.b("q", (int)6423, (long)(0x481347B311C18EBDL ^ l));
                    this.modeEntry4 = new ri(this.selectSetting2, N9.N((int[])nArray4));
                    int[] nArray5 = new int[Ambience.b("q", (int)8253, (long)(0x785E11890E23781L ^ l))];
                    nArray5[0] = (int)Ambience.b("q", (int)14146, (long)(0x6A7EA99D08A620D1L ^ l));
                    nArray5[1] = (int)Ambience.b("q", (int)14429, (long)(0x5D2CA09EB5C7AFFAL ^ l));
                    nArray5[2] = (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l));
                    nArray5[3] = (int)Ambience.b("q", (int)23497, (long)(0x72F0AD9876FACC5DL ^ l));
                    nArray5[4] = (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l));
                    nArray5[5] = (int)Ambience.b("q", (int)29085, (long)(0x654E984988EBE638L ^ l));
                    this.selectSetting3 = new bZ(N9.N((int[])nArray5));
                    this.modeEntry5 = new ri(this.selectSetting3, N9.N((int[])new int[]{(int)Ambience.b("q", (int)32069, (long)(0x6BB17833C1C96AC7L ^ l)), (int)Ambience.b("q", (int)7156, (long)(0x9D33D4C130F8C4AL ^ l)), (int)Ambience.b("q", (int)27939, (long)(0x1C03D066187CFAA8L ^ l)), (int)Ambience.b("q", (int)19253, (long)(0x6FDF27FE91CDC86L ^ l))}));
                    int[] nArray6 = new int[Ambience.b("q", (int)11812, (long)(0x639CC8DA4B4A39A2L ^ l))];
                    nArray6[0] = (int)Ambience.b("q", (int)7900, (long)(0x3C3B14F0CC7E8971L ^ l));
                    nArray6[1] = (int)Ambience.b("q", (int)6400, (long)(0x83420C310318EBBL ^ l));
                    nArray6[2] = (int)Ambience.b("q", (int)14429, (long)(0x5D2CA09EB5C7AFFAL ^ l));
                    nArray6[3] = (int)Ambience.b("q", (int)19253, (long)(0x6FDF27FE91CDC86L ^ l));
                    nArray6[4] = (int)Ambience.b("q", (int)3591, (long)(0x2E45B88ADEE7198EL ^ l));
                    nArray6[5] = (int)Ambience.b("q", (int)19253, (long)(0x6FDF27FE91CDC86L ^ l));
                    nArray6[Ambience.b("q", (int)8253, (long)(0x785E11890E23781L ^ l))] = (int)Ambience.b("q", (int)17090, (long)(0x1BF0169F6BC8557DL ^ l));
                    this.modeEntry6 = new ri(this.selectSetting3, N9.N((int[])nArray6));
                    this.modeEntry7 = new ri(this.selectSetting3, N9.N((int[])new int[]{(int)Ambience.b("q", (int)32069, (long)(0x6BB17833C1C96AC7L ^ l)), (int)Ambience.b("q", (int)7156, (long)(0x9D33D4C130F8C4AL ^ l)), (int)Ambience.b("q", (int)24213, (long)(0x3B4653FB7B0BC92DL ^ l))}));
                    int[] nArray7 = new int[Ambience.b("q", (int)11812, (long)(0x639CC8DA4B4A39A2L ^ l))];
                    nArray7[0] = (int)Ambience.b("q", (int)5773, (long)(0x6742D37E3C9B0107L ^ l));
                    nArray7[1] = (int)Ambience.b("q", (int)9452, (long)(0x5FD112B872673379L ^ l));
                    nArray7[2] = (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l));
                    nArray7[3] = (int)Ambience.b("q", (int)19253, (long)(0x6FDF27FE91CDC86L ^ l));
                    nArray7[4] = (int)Ambience.b("q", (int)3591, (long)(0x2E45B88ADEE7198EL ^ l));
                    nArray7[5] = (int)Ambience.b("q", (int)19253, (long)(0x6FDF27FE91CDC86L ^ l));
                    nArray7[Ambience.b("q", (int)8253, (long)(0x785E11890E23781L ^ l))] = (int)Ambience.b("q", (int)17090, (long)(0x1BF0169F6BC8557DL ^ l));
                    this.modeEntry8 = new ri(this.selectSetting3, N9.N((int[])nArray7));
                    int[] nArray8 = new int[Ambience.b("q", (int)8253, (long)(0x785E11890E23781L ^ l))];
                    nArray8[0] = (int)Ambience.b("q", (int)23733, (long)(0x1404486590484B19L ^ l));
                    nArray8[1] = (int)Ambience.b("q", (int)22466, (long)(0x4A3D8D9771C054L ^ l));
                    nArray8[2] = (int)Ambience.b("q", (int)19253, (long)(0x6FDF27FE91CDC86L ^ l));
                    nArray8[3] = (int)Ambience.b("q", (int)23497, (long)(0x72F0AD9876FACC5DL ^ l));
                    nArray8[4] = (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l));
                    nArray8[5] = (int)Ambience.b("q", (int)29085, (long)(0x654E984988EBE638L ^ l));
                    this.modeEntry9 = new ri(this.selectSetting3, N9.N((int[])nArray8));
                    this.modeEntry10 = new ri(this.selectSetting3, N9.N((int[])new int[]{(int)Ambience.b("q", (int)17660, (long)(0x2FB66C1A23085348L ^ l)), (int)Ambience.b("q", (int)3591, (long)(0x2E45B88ADEE7198EL ^ l)), (int)Ambience.b("q", (int)17090, (long)(0x1BF0169F6BC8557DL ^ l)), (int)Ambience.b("q", (int)12260, (long)(0x1C88331E27C6385EL ^ l)), (int)Ambience.b("q", (int)29085, (long)(0x654E984988EBE638L ^ l))}));
                    int[] nArray9 = new int[Ambience.b("q", (int)17642, (long)(0x7C2BCD07E75F5353L ^ l))];
                    nArray9[0] = (int)Ambience.b("q", (int)20224, (long)(0x5882DD69A30ED8B1L ^ l));
                    nArray9[1] = (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l));
                    nArray9[2] = (int)Ambience.b("q", (int)7156, (long)(0x9D33D4C130F8C4AL ^ l));
                    nArray9[3] = (int)Ambience.b("q", (int)7218, (long)(0x301F7BD68FEA0B96L ^ l));
                    nArray9[4] = (int)Ambience.b("q", (int)20489, (long)(0x74B4CEE83BF64781L ^ l));
                    nArray9[5] = (int)Ambience.b("q", (int)26258, (long)(0x58FDBB3A607A7115L ^ l));
                    nArray9[Ambience.b("q", (int)8253, (long)(0x785E11890E23781L ^ l))] = (int)Ambience.b("q", (int)3591, (long)(0x2E45B88ADEE7198EL ^ l));
                    nArray9[Ambience.b("q", (int)11812, (long)(0x639CC8DA4B4A39A2L ^ l))] = (int)Ambience.b("q", (int)6423, (long)(0x481347B311C18EBDL ^ l));
                    nArray9[Ambience.b("q", (int)12611, (long)(0x51EA6268B012A6DCL ^ l))] = (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l));
                    this.modeEntry11 = new ri(this.selectSetting3, N9.N((int[])nArray9));
                    this.sliderSetting = new bN(N9.N((int[])new int[]{(int)Ambience.b("q", (int)17225, (long)(0xE71269A48CED4E0L ^ l)), (int)Ambience.b("q", (int)7156, (long)(0x9D33D4C130F8C4AL ^ l)), (int)Ambience.b("q", (int)7218, (long)(0x301F7BD68FEA0B96L ^ l)), (int)Ambience.b("q", (int)22466, (long)(0x4A3D8D9771C054L ^ l)), (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l))})).N(100.0).j(0.0).B(24000.0).F(0.0).P((String)((Object)Ambience.a("l", (int)968, (long)(0x70E8B8FED5425B41L ^ l))));
                    this.X = (AU)new AU((xr)this, N9.N((int[])new int[]{(int)Ambience.b("q", (int)26258, (long)(0x58FDBB3A607A7115L ^ l)), (int)Ambience.b("q", (int)3591, (long)(0x2E45B88ADEE7198EL ^ l)), (int)Ambience.b("q", (int)6423, (long)(0x481347B311C18EBDL ^ l)), (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l))})).P(true).u(new AY[]{this.selectSetting2, this.selectSetting3, this.sliderSetting});
                    this.selectSetting4 = new bZ(N9.N((int[])new int[]{(int)Ambience.b("q", (int)26258, (long)(0x58FDBB3A607A7115L ^ l)), (int)Ambience.b("q", (int)24213, (long)(0x3B4653FB7B0BC92DL ^ l)), (int)Ambience.b("q", (int)21526, (long)(0xB3AE9BFD22943ABL ^ l)), (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l))}));
                    this.modeEntry12 = new ri(this.selectSetting4, N9.N((int[])new int[]{(int)Ambience.b("q", (int)10639, (long)(0x58601DE090983E27L ^ l)), (int)Ambience.b("q", (int)7218, (long)(0x301F7BD68FEA0B96L ^ l)), (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l)), (int)Ambience.b("q", (int)7156, (long)(0x9D33D4C130F8C4AL ^ l)), (int)Ambience.b("q", (int)14429, (long)(0x5D2CA09EB5C7AFFAL ^ l))}));
                    this.modeEntry13 = new ri(this.selectSetting4, N9.N((int[])new int[]{(int)Ambience.b("q", (int)20224, (long)(0x5882DD69A30ED8B1L ^ l)), (int)Ambience.b("q", (int)7156, (long)(0x9D33D4C130F8C4AL ^ l)), (int)Ambience.b("q", (int)3591, (long)(0x2E45B88ADEE7198EL ^ l)), (int)Ambience.b("q", (int)19253, (long)(0x6FDF27FE91CDC86L ^ l))}));
                    int[] nArray10 = new int[Ambience.b("q", (int)11812, (long)(0x639CC8DA4B4A39A2L ^ l))];
                    nArray10[0] = (int)Ambience.b("q", (int)26258, (long)(0x58FDBB3A607A7115L ^ l));
                    nArray10[1] = (int)Ambience.b("q", (int)12260, (long)(0x1C88331E27C6385EL ^ l));
                    nArray10[2] = (int)Ambience.b("q", (int)22466, (long)(0x4A3D8D9771C054L ^ l));
                    nArray10[3] = (int)Ambience.b("q", (int)19253, (long)(0x6FDF27FE91CDC86L ^ l));
                    nArray10[4] = (int)Ambience.b("q", (int)17918, (long)(0x581427FA17DAD267L ^ l));
                    nArray10[5] = (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l));
                    nArray10[Ambience.b("q", (int)8253, (long)(0x785E11890E23781L ^ l))] = (int)Ambience.b("q", (int)14429, (long)(0x5D2CA09EB5C7AFFAL ^ l));
                    this.modeEntry14 = new ri(this.selectSetting4, N9.N((int[])nArray10));
                    this.modeEntry15 = new ri(this.selectSetting4, N9.N((int[])new int[]{(int)Ambience.b("q", (int)23733, (long)(0x1404486590484B19L ^ l)), (int)Ambience.b("q", (int)19253, (long)(0x6FDF27FE91CDC86L ^ l)), (int)Ambience.b("q", (int)6400, (long)(0x83420C310318EBBL ^ l)), (int)Ambience.b("q", (int)27939, (long)(0x1C03D066187CFAA8L ^ l))}));
                    int[] nArray11 = new int[Ambience.b("q", (int)11812, (long)(0x639CC8DA4B4A39A2L ^ l))];
                    nArray11[0] = (int)Ambience.b("q", (int)992, (long)(0x44C1D8B95072946FL ^ l));
                    nArray11[1] = (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l));
                    nArray11[2] = (int)Ambience.b("q", (int)7156, (long)(0x9D33D4C130F8C4AL ^ l));
                    nArray11[3] = (int)Ambience.b("q", (int)29085, (long)(0x654E984988EBE638L ^ l));
                    nArray11[4] = (int)Ambience.b("q", (int)12260, (long)(0x1C88331E27C6385EL ^ l));
                    nArray11[5] = (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l));
                    nArray11[Ambience.b("q", (int)8253, (long)(0x785E11890E23781L ^ l))] = (int)Ambience.b("q", (int)14429, (long)(0x5D2CA09EB5C7AFFAL ^ l));
                    this.l = (AU)new AU((xr)this, N9.N((int[])nArray11)).P(true).u(new AY[]{this.selectSetting4});
                    this.selectSetting5 = new bZ(N9.N((int[])new int[]{(int)Ambience.b("q", (int)7900, (long)(0x3C3B14F0CC7E8971L ^ l)), (int)Ambience.b("q", (int)6400, (long)(0x83420C310318EBBL ^ l)), (int)Ambience.b("q", (int)17918, (long)(0x581427FA17DAD267L ^ l)), (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l))}));
                    this.modeEntry16 = new ri(this.selectSetting5, N9.N((int[])new int[]{(int)Ambience.b("q", (int)10639, (long)(0x58601DE090983E27L ^ l)), (int)Ambience.b("q", (int)7218, (long)(0x301F7BD68FEA0B96L ^ l)), (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l)), (int)Ambience.b("q", (int)7156, (long)(0x9D33D4C130F8C4AL ^ l)), (int)Ambience.b("q", (int)14429, (long)(0x5D2CA09EB5C7AFFAL ^ l))}));
                    int[] nArray12 = new int[Ambience.b("q", (int)12611, (long)(0x51EA6268B012A6DCL ^ l))];
                    nArray12[0] = (int)Ambience.b("q", (int)5193, (long)(0xC826E3B4A2383FCL ^ l));
                    nArray12[1] = (int)Ambience.b("q", (int)9452, (long)(0x5FD112B872673379L ^ l));
                    nArray12[2] = (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l));
                    nArray12[3] = (int)Ambience.b("q", (int)14429, (long)(0x5D2CA09EB5C7AFFAL ^ l));
                    nArray12[4] = (int)Ambience.b("q", (int)14429, (long)(0x5D2CA09EB5C7AFFAL ^ l));
                    nArray12[5] = (int)Ambience.b("q", (int)3591, (long)(0x2E45B88ADEE7198EL ^ l));
                    nArray12[Ambience.b("q", (int)8253, (long)(0x785E11890E23781L ^ l))] = (int)Ambience.b("q", (int)17918, (long)(0x581427FA17DAD267L ^ l));
                    nArray12[Ambience.b("q", (int)11812, (long)(0x639CC8DA4B4A39A2L ^ l))] = (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l));
                    this.modeEntry17 = new ri(this.selectSetting5, N9.N((int[])nArray12)).a();
                    this.modeEntry18 = new ri(this.selectSetting5, N9.N((int[])new int[]{(int)Ambience.b("q", (int)11533, (long)(0x6940859761FCBABAL ^ l)), (int)Ambience.b("q", (int)7218, (long)(0x301F7BD68FEA0B96L ^ l)), (int)Ambience.b("q", (int)22466, (long)(0x4A3D8D9771C054L ^ l)), (int)Ambience.b("q", (int)14429, (long)(0x5D2CA09EB5C7AFFAL ^ l))}));
                    this.colorSetting2 = new AG(N9.N((int[])new int[]{(int)Ambience.b("q", (int)10639, (long)(0x58601DE090983E27L ^ l)), (int)Ambience.b("q", (int)6400, (long)(0x83420C310318EBBL ^ l)), (int)Ambience.b("q", (int)7218, (long)(0x301F7BD68FEA0B96L ^ l)), (int)Ambience.b("q", (int)6400, (long)(0x83420C310318EBBL ^ l)), (int)Ambience.b("q", (int)14429, (long)(0x5D2CA09EB5C7AFFAL ^ l))})).w(C0b.S((pD)_P.y().e().z())).F(false);
                    this.sD = new bJ(N9.N((int[])new int[]{(int)Ambience.b("q", (int)20224, (long)(0x5882DD69A30ED8B1L ^ l)), (int)Ambience.b("q", (int)7156, (long)(0x9D33D4C130F8C4AL ^ l)), (int)Ambience.b("q", (int)19253, (long)(0x6FDF27FE91CDC86L ^ l)), (int)Ambience.b("q", (int)17090, (long)(0x1BF0169F6BC8557DL ^ l)), (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l))})).O(1.0).E(0.0).S(256.0).h(64.0, 128.0).E((String)((Object)Ambience.a("l", (int)11692, (long)(0x590476AC3D607527L ^ l))));
                    int[] nArray13 = new int[Ambience.b("q", (int)26798, (long)(0x681214689B31FF1CL ^ l))];
                    nArray13[0] = (int)Ambience.b("q", (int)11533, (long)(0x6940859761FCBABAL ^ l));
                    nArray13[1] = (int)Ambience.b("q", (int)7218, (long)(0x301F7BD68FEA0B96L ^ l));
                    nArray13[2] = (int)Ambience.b("q", (int)22466, (long)(0x4A3D8D9771C054L ^ l));
                    nArray13[3] = (int)Ambience.b("q", (int)14429, (long)(0x5D2CA09EB5C7AFFAL ^ l));
                    nArray13[4] = (int)Ambience.b("q", (int)20489, (long)(0x74B4CEE83BF64781L ^ l));
                    nArray13[5] = (int)Ambience.b("q", (int)23733, (long)(0x1404486590484B19L ^ l));
                    nArray13[Ambience.b("q", (int)8253, (long)(0x785E11890E23781L ^ l))] = (int)Ambience.b("q", (int)29085, (long)(0x654E984988EBE638L ^ l));
                    nArray13[Ambience.b("q", (int)11812, (long)(0x639CC8DA4B4A39A2L ^ l))] = (int)Ambience.b("q", (int)14429, (long)(0x5D2CA09EB5C7AFFAL ^ l));
                    nArray13[Ambience.b("q", (int)12611, (long)(0x51EA6268B012A6DCL ^ l))] = (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l));
                    nArray13[Ambience.b("q", (int)17642, (long)(0x7C2BCD07E75F5353L ^ l))] = (int)Ambience.b("q", (int)19253, (long)(0x6FDF27FE91CDC86L ^ l));
                    nArray13[Ambience.b("q", (int)18670, (long)(0x38312A41F1A55F7FL ^ l))] = (int)Ambience.b("q", (int)17090, (long)(0x1BF0169F6BC8557DL ^ l));
                    nArray13[Ambience.b("q", (int)26052, (long)(0x5F54D1E82E0E7244L ^ l))] = (int)Ambience.b("q", (int)29085, (long)(0x654E984988EBE638L ^ l));
                    nArray13[Ambience.b("q", (int)16614, (long)(0x45778004BC8C577BL ^ l))] = (int)Ambience.b("q", (int)12260, (long)(0x1C88331E27C6385EL ^ l));
                    this.sliderSetting2 = new bN(N9.N((int[])nArray13)).N(0.05).j(0.1).B(10.0).F(1.0);
                    CallSite callSite = Ambience.d("m", (long)4912162731711607703L, (long)l);
                    try {
                        try {
                            int[] nArray14 = new int[Ambience.b("q", (int)26052, (long)(0x5F54D1E82E0E7244L ^ l))];
                            nArray14[0] = (int)Ambience.b("q", (int)11533, (long)(0x6940859761FCBABAL ^ l));
                            nArray14[1] = (int)Ambience.b("q", (int)7218, (long)(0x301F7BD68FEA0B96L ^ l));
                            nArray14[2] = (int)Ambience.b("q", (int)22466, (long)(0x4A3D8D9771C054L ^ l));
                            nArray14[3] = (int)Ambience.b("q", (int)14429, (long)(0x5D2CA09EB5C7AFFAL ^ l));
                            nArray14[4] = (int)Ambience.b("q", (int)20489, (long)(0x74B4CEE83BF64781L ^ l));
                            nArray14[5] = (int)Ambience.b("q", (int)5193, (long)(0xC826E3B4A2383FCL ^ l));
                            nArray14[Ambience.b("q", (int)8253, (long)(0x785E11890E23781L ^ l))] = (int)Ambience.b("q", (int)603, (long)(0x6E3F4D7CAA5015D5L ^ l));
                            nArray14[Ambience.b("q", (int)11812, (long)(0x639CC8DA4B4A39A2L ^ l))] = (int)Ambience.b("q", (int)603, (long)(0x6E3F4D7CAA5015D5L ^ l));
                            nArray14[Ambience.b("q", (int)12611, (long)(0x51EA6268B012A6DCL ^ l))] = (int)Ambience.b("q", (int)23497, (long)(0x72F0AD9876FACC5DL ^ l));
                            nArray14[Ambience.b("q", (int)17642, (long)(0x7C2BCD07E75F5353L ^ l))] = (int)Ambience.b("q", (int)3622, (long)(0x6B5B577019D399B1L ^ l));
                            nArray14[Ambience.b("q", (int)18670, (long)(0x38312A41F1A55F7FL ^ l))] = (int)Ambience.b("q", (int)29085, (long)(0x654E984988EBE638L ^ l));
                            this.sliderSetting3 = new bN(N9.N((int[])nArray14)).N(0.5).j(1.0).B(12.0).F(5.0);
                            int[] nArray15 = new int[Ambience.b("q", (int)26052, (long)(0x5F54D1E82E0E7244L ^ l))];
                            nArray15[0] = (int)Ambience.b("q", (int)17660, (long)(0x2FB66C1A23085348L ^ l));
                            nArray15[1] = (int)Ambience.b("q", (int)6400, (long)(0x83420C310318EBBL ^ l));
                            nArray15[2] = (int)Ambience.b("q", (int)20489, (long)(0x74B4CEE83BF64781L ^ l));
                            nArray15[3] = (int)Ambience.b("q", (int)23733, (long)(0x1404486590484B19L ^ l));
                            nArray15[4] = (int)Ambience.b("q", (int)23948, (long)(0x4A559444A7A34A1EL ^ l));
                            nArray15[5] = (int)Ambience.b("q", (int)24213, (long)(0x3B4653FB7B0BC92DL ^ l));
                            nArray15[Ambience.b("q", (int)8253, (long)(0x785E11890E23781L ^ l))] = (int)Ambience.b("q", (int)20489, (long)(0x74B4CEE83BF64781L ^ l));
                            nArray15[Ambience.b("q", (int)11812, (long)(0x639CC8DA4B4A39A2L ^ l))] = (int)Ambience.b("q", (int)11533, (long)(0x6940859761FCBABAL ^ l));
                            nArray15[Ambience.b("q", (int)12611, (long)(0x51EA6268B012A6DCL ^ l))] = (int)Ambience.b("q", (int)7218, (long)(0x301F7BD68FEA0B96L ^ l));
                            nArray15[Ambience.b("q", (int)17642, (long)(0x7C2BCD07E75F5353L ^ l))] = (int)Ambience.b("q", (int)22466, (long)(0x4A3D8D9771C054L ^ l));
                            nArray15[Ambience.b("q", (int)18670, (long)(0x38312A41F1A55F7FL ^ l))] = (int)Ambience.b("q", (int)14429, (long)(0x5D2CA09EB5C7AFFAL ^ l));
                            this.modeSetting = (AQ)new AQ(N9.N((int[])nArray15)).A((Object)false);
                            int[] nArray16 = new int[Ambience.b("q", (int)26798, (long)(0x681214689B31FF1CL ^ l))];
                            nArray16[0] = (int)Ambience.b("q", (int)23733, (long)(0x1404486590484B19L ^ l));
                            nArray16[1] = (int)Ambience.b("q", (int)24213, (long)(0x3B4653FB7B0BC92DL ^ l));
                            nArray16[2] = (int)Ambience.b("q", (int)19253, (long)(0x6FDF27FE91CDC86L ^ l));
                            nArray16[3] = (int)Ambience.b("q", (int)19841, (long)(0x645D7DCBF8455A1BL ^ l));
                            nArray16[4] = (int)Ambience.b("q", (int)20489, (long)(0x74B4CEE83BF64781L ^ l));
                            nArray16[5] = (int)Ambience.b("q", (int)992, (long)(0x44C1D8B95072946FL ^ l));
                            nArray16[Ambience.b("q", (int)8253, (long)(0x785E11890E23781L ^ l))] = (int)Ambience.b("q", (int)3591, (long)(0x2E45B88ADEE7198EL ^ l));
                            nArray16[Ambience.b("q", (int)11812, (long)(0x639CC8DA4B4A39A2L ^ l))] = (int)Ambience.b("q", (int)29085, (long)(0x654E984988EBE638L ^ l));
                            nArray16[Ambience.b("q", (int)12611, (long)(0x51EA6268B012A6DCL ^ l))] = (int)Ambience.b("q", (int)12260, (long)(0x1C88331E27C6385EL ^ l));
                            nArray16[Ambience.b("q", (int)17642, (long)(0x7C2BCD07E75F5353L ^ l))] = (int)Ambience.b("q", (int)20489, (long)(0x74B4CEE83BF64781L ^ l));
                            nArray16[Ambience.b("q", (int)18670, (long)(0x38312A41F1A55F7FL ^ l))] = (int)Ambience.b("q", (int)23733, (long)(0x1404486590484B19L ^ l));
                            nArray16[Ambience.b("q", (int)26052, (long)(0x5F54D1E82E0E7244L ^ l))] = (int)Ambience.b("q", (int)23948, (long)(0x4A559444A7A34A1EL ^ l));
                            nArray16[Ambience.b("q", (int)16614, (long)(0x45778004BC8C577BL ^ l))] = (int)Ambience.b("q", (int)24213, (long)(0x3B4653FB7B0BC92DL ^ l));
                            this.modeSetting2 = (AQ)new AQ(N9.N((int[])nArray16)).A((Object)true);
                            AY[] aYArray = new AY[Ambience.b("q", (int)11812, (long)(0x639CC8DA4B4A39A2L ^ l))];
                            aYArray[0] = this.selectSetting5;
                            aYArray[1] = this.colorSetting2;
                            aYArray[2] = this.sD;
                            aYArray[3] = this.sliderSetting2;
                            aYArray[4] = this.sliderSetting3;
                            aYArray[5] = this.modeSetting;
                            aYArray[Ambience.b("q", (int)8253, (long)(0x785E11890E23781L ^ l))] = this.modeSetting2;
                            this.G = (AU)new AU((xr)this, N9.N((int[])new int[]{(int)Ambience.b("q", (int)26364, (long)(0x32CABB83B864717FL ^ l)), (int)Ambience.b("q", (int)6400, (long)(0x83420C310318EBBL ^ l)), (int)Ambience.b("q", (int)17090, (long)(0x1BF0169F6BC8557DL ^ l))})).P(true).u(aYArray);
                            this.S = new ArrayList<Hz>();
                            this.f = new jO();
                            this.F.O().j().B(8.0).F(4.0);
                            this.F.O().R().B(100.0).F(40.0);
                            this.selectSetting3.P(() -> this.selectSetting2.L(0));
                            this.sliderSetting.P(() -> this.selectSetting2.L(1));
                            this.colorSetting2.P(() -> this.Y(l2));
                            this.sD.P(() -> this.Y(l2));
                            this.sliderSetting2.P(() -> ((ri)this.modeEntry18).P());
                            this.sliderSetting3.P(() -> ((ri)this.modeEntry18).P());
                            this.modeSetting.P(() -> ((ri)this.modeEntry18).P());
                            this.modeSetting2.P(() -> this.Y(l2));
                            this.I = new e2();
                            if (callSite == null) break block4;
                            if (Ambience.d("m", (long)4912154368920849875L, (long)l) == false) break block5;
                        }
                        catch (Pl pl) {
                            throw Ambience.d("m", (Object)((Object)pl), (long)4912086657543994169L, (long)l);
                        }
                        bl = false;
                        break block6;
                    }
                    catch (Pl pl) {
                        throw Ambience.d("m", (Object)((Object)pl), (long)4912086657543994169L, (long)l);
                    }
                }
                bl = true;
            }
            Ambience.d("m", (boolean)bl, (long)4912300834480958252L, (long)l);
        }
    }

    public boolean f() {
        return this.G.F() && (this.modeEntry17.P() || this.modeEntry18.P());
    }

    public boolean b() {
        return this.G.F() && this.modeEntry16.P();
    }

    public boolean w() {
        return this.G.F() && this.modeEntry18.P();
    }

    private boolean Y(long param1) {
        return this.modeEntry17.P() || this.modeEntry18.P();
    }

    public boolean E() {
        boolean bl;
        block8: {
            block7: {
                Ambience u62;
                CallSite callSite;
                long l;
                block6: {
                    l = ab ^ 0x3DA8CD2592B6L;
                    callSite = Ambience.d("m", (long)4505846369492027707L, (long)l);
                    try {
                        try {
                            u62 = this;
                            if (callSite != null) break block6;
                            if (!u62.L()) break block7;
                        }
                        catch (Pl pl) {
                            throw Ambience.d("m", (Object)((Object)pl), (long)4505647290815545749L, (long)l);
                        }
                        u62 = this;
                    }
                    catch (Pl pl) {
                        throw Ambience.d("m", (Object)((Object)pl), (long)4505647290815545749L, (long)l);
                    }
                }
                try {
                    bl = u62.X.F();
                    if (callSite != null) break block8;
                    if (!bl) break block7;
                }
                catch (Pl pl) {
                    throw Ambience.d("m", (Object)((Object)pl), (long)4505647290815545749L, (long)l);
                }
                bl = true;
                break block8;
            }
            bl = false;
        }
        return bl;
    }

    public void R() {
        super.R();
        this.R = this.K();
    }

    public void W() {
        super.W();
        if (an.L.B().j() != null) {
            this.I.F(an.L.B().j());
        }
        this.I.v();
        this.S.clear();
    }

    @EventHandler
    public void T(Yr var1) {
        this.I.v();
        this.S.clear();
    }

    @EventHandler
    public void Y(Y5 param1) {
         
















        throw new IllegalStateException("Decompilation failed");
    }

    @Nullable
    public oD f(cC var1) {
        try {
            if (var1 == cC.A) {
                return oD.Q;
            }
        } catch (Pl var2) {
            throw a(var2);
        }

        return null;
    }

    public void x(cC param1, J param2, Dw param3) {
        block38: {
            block34: {
                block35: {
                    block33: {
                        local4_4 = Ambience.ab ^ 56069682173399L;
                        local6_5 = local4_4 ^ 121370503317300L;
                        local8_6 = Ambience.d("m", (long)-5051081444611928486L, (long)local4_4);
                        v0 = local14_7 = this.w.F();
                        try {
                            if (local8_6 != null) break block33;
                            if (v0 != 0) {
                            }

                        }
                        catch (Pl v1) {
                            throw Ambience.d("m", (Object)v1, (long)-5051269664544684300L, (long)local4_4);
                        }
                        local15_8 = local14_7 ^ Ambience.b("q", (int)1750, (long)(621772364891843760L ^ local4_4));
                        try {
                            if (local8_6 == null) break block34;

                            

                            v0 = local14_7 ^ Ambience.b("q", (int)17880, (long)(9034094726590967697L ^ local4_4));
                        }
                        catch (Pl v2) {
                            throw Ambience.d("m", (Object)v2, (long)-5051269664544684300L, (long)local4_4);
                        }
                    }
                    local15_8 = v0;
                    try {
                        if (local8_6 == null) break block34;

                        

                        while (true) {
                            v3 = this.S.isEmpty();
                            if (local8_6 != null) break block35;
                            break;
                        }
                    }
                    catch (Pl v4) {
                        throw Ambience.d("m", (Object)v4, (long)-5051269664544684300L, (long)local4_4);
                    }
                    local14_7 = v3;
                    if (v3 == 0) {}
                    local15_8 = local14_7 ^ Ambience.b("q", (int)12695, (long)(9061305505132370902L ^ local4_4));
                    try {
                        if (local8_6 == null) break block34;

                        

                        v3 = local14_7 ^ Ambience.b("q", (int)10284, (long)(5006469367084859983L ^ local4_4));
                    }
                    catch (Pl v5) {
                        throw Ambience.d("m", (Object)v5, (long)-5051269664544684300L, (long)local4_4);
                    }
                }
                local15_8 = v3;
                if (local8_6 != null) {
                    return;
                }
            }
            switch (local15_8 ^ local14_7 ^ Ambience.b("q", (int)17880, (long)(9034094726590967697L ^ local4_4))) {
                case 1: {
                    continue;
                }
                case 0:
                case 2: {
                    return;
                }
                case 3: {
                    local9_9 = local2_2.q();
                    local10_10 = this.S.iterator();
                    break;
                }
                default: {
                    throw null;
                }
            }
            while (local10_10.hasNext()) {
                block36: {
                    block37: {
                        local11_11 = local10_10.next();
                        try {
                            try {
                                try {
                                    try {
                                        v6 = local11_11;
                                        if (local8_6 != null) break block36;
                                        if (v6.w) break block37;
                                    }
                                    catch (Pl v7) {
                                        throw Ambience.d("m", (Object)v7, (long)-5051269664544684300L, (long)local4_4);
                                    }
                                    v6 = local11_11;
                                    if (local8_6 != null) break block36;
                                }
                                catch (Pl v8) {
                                    throw Ambience.d("m", (Object)v8, (long)-5051269664544684300L, (long)local4_4);
                                }
                                if (!v6.R.C(local11_11.d)) break block37;
                            }
                            catch (Pl v9) {
                                throw Ambience.d("m", (Object)v9, (long)-5051269664544684300L, (long)local4_4);
                            }
                            local11_11.w = Ambience.b("q", (int)29928, (long)(2134748499931176616L ^ local4_4));
                        }
                        catch (Pl v10) {
                            throw Ambience.d("m", (Object)v10, (long)-5051269664544684300L, (long)local4_4);
                        }
                    }
                    v6 = local11_11;
                }
                try {
                    v11 = v6.B;
                    v12 = local11_11.w != false ? 0.0f : 1.0f;
                }
                catch (Pl v13) {
                    throw Ambience.d("m", (Object)v13, (long)-5051269664544684300L, (long)local4_4);
                }
                v11.s(v12, (t)Hz.j);
                if (local8_6 == null) continue;
            }
            local10_10 = this.colorSetting.C().y((UnaryOperator)null);
            local11_12 = this.F.H();
            try {
                v14 = local11_12 != false ? Rc.I() : local3_3.U();
            }
            catch (Pl v15) {
                throw Ambience.d("m", (Object)v15, (long)-5051269664544684300L, (long)local4_4);
            }
            local12_13 = v14;
            try {
                try {
                    v16 = this;
                    if (local8_6 != null) break block38;
                    v17 = new Object[5];
                    v17[4] = this.F.D();
                    v17[3] = Float.valueOf(local9_9);
                    v17[2] = local6_5;
                    v17[1] = local10_10;
                    v17[0] = local12_13;
                    v16.I(v17);
                    if (local11_12 == false) return;
                }
                catch (Pl v18) {
                    throw Ambience.d("m", (Object)v18, (long)-5051269664544684300L, (long)local4_4);
                }
                v16 = this;
            }
            catch (Pl v19) {
                throw Ambience.d("m", (Object)v19, (long)-5051269664544684300L, (long)local4_4);
            }
        }
        local13_14 = v16.F.G();
        this.f.r(local13_14.j().O()).I(this.F.j(local10_10)).i(xJ.P).y(true).k(1.0f).x(local13_14.R().O()).w(local13_14.F().c());
        ia.N().z().Y(this.f, (Runnable)null);
    }

    private void I(Object[] var1) {
        float var2;
        String[] var8;
        boolean var10;
        bT var11;
        long var23;
{
            boolean var7 = (Boolean)var1[4];
            long var5 = (Long)var1[2];
            C0D var4 = (C0D)var1[0];
            var2 = (Float)var1[3];
            pD var3 = (pD)var1[1];
            String[] var10000 = new String[0];
            s1 var9 = ia.N().R().k();
            var8 = var10000;
            var10 = this.modeEntry.P();
            if (var7) {
                var11 = var4.x(a2.C, a2.T(Fh.h(0  ), var3), i3.o);
                float var12 = this.F.w();

                for (Hz var14 : this.S) {
                    if (1L > var23 || var8 != null) {
                         ;
                    }

                    float var15 = var14.B.D();
                    mz var16 = BS.k(var14.o, var14.C, var2);
                    float var17 = this.F.l(var14.K);
                    var11.r(a2.B(var16, var9, -var17 / 2.0, -var17 / 2.0, 0.0, var17, var17), od.T.m(255.0F * var15 * var12));
                    if (var8 != null) {
                        break;
                    }
                }
            }

            var11 = var4.x(a2.L, a2.r(var3.h(KO.Z)).g(false), i3.o);
            if (-6428151744491742630L <= var23) {
            }
        }

        CPq var30;
{

                if (var10) {
                    var30 = a2.h;
                     ;
                }

            var30 = a2.s;
        }

        CPq var24 = var30;

{

                if (var10) {
                    var30 = a2.n;
                     ;
                }

            var30 = a2.c;
        }

        CPq var25 = var30;
        CFo var26 = new CFo(1.0, 0.0, 1.0, 0.0);

        for (Hz var28 : this.S) {
            float var29 = var28.B.D();
            mz var18 = BS.k(var28.o, var28.C, var2);
            mz var19 = BS.k(var28.F, var28.k, var2);
            CJ5 var20 = Cut.g(
                    new cI(var18.l, var18.W, var18.T), s1.V(cI.S, var19.l).I(s1.V(cI.p, var19.W)).I(s1.V(cI.n, var19.T)), new cI(var28.K, var28.K, var28.K)
                )
                .J();
            a2.r(var11, var24, var20, od.T.m(255.0F * var29 * 0.4F), var26);
            a2.r(var11, var25, var20, od.T.m(205.0F * var29), var26);
            if (var8 != null) {
                break;
            }
        }
    }

    @EventHandler
    public void y(Yo param1) {
        Di di;
        long l;
        block20: {
            Di di2;
            block21: {
                L7 l7;
                jk jk2;
                block26: {
                    L7 l72;
                    block27: {
                        CallSite callSite;
                        block24: {
                            block25: {
                                block22: {
                                    block23: {
                                        l = ab ^ 0x4198F43EE561L;
                                        di2 = yo.i();
                                        callSite = Ambience.d("m", (long)5282871167736430316L, (long)l);
                                        try {
                                            di = di2;
                                            if (callSite != null) break block20;
                                            if (!(di instanceof jk)) break block21;
                                        }
                                        catch (Pl pl) {
                                            throw Ambience.d("m", (Object)((Object)pl), (long)5282786576782882370L, (long)l);
                                        }
                                        jk2 = (jk)di2;
                                        l72 = jk2.C();
                                        try {
                                            try {
                                                l7 = l72;
                                                if (callSite != null) break block22;
                                                if (l7 != L7.R) break block23;
                                            }
                                            catch (Pl pl) {
                                                throw Ambience.d("m", (Object)((Object)pl), (long)5282786576782882370L, (long)l);
                                            }
                                            this.I.j(1.0f);
                                            yo.e(true);
                                        }
                                        catch (Pl pl) {
                                            throw Ambience.d("m", (Object)((Object)pl), (long)5282786576782882370L, (long)l);
                                        }
                                    }
                                    l7 = l72;
                                }
                                try {
                                    try {
                                        if (callSite != null) break block24;
                                        if (l7 != L7.W) break block25;
                                    }
                                    catch (Pl pl) {
                                        throw Ambience.d("m", (Object)((Object)pl), (long)5282786576782882370L, (long)l);
                                    }
                                    this.I.j(0.0f);
                                    yo.e(true);
                                }
                                catch (Pl pl) {
                                    throw Ambience.d("m", (Object)((Object)pl), (long)5282786576782882370L, (long)l);
                                }
                            }
                            l7 = l72;
                        }
                        try {
                            try {
                                if (callSite != null) break block26;
                                if (l7 != L7.z) break block27;
                            }
                            catch (Pl pl) {
                                throw Ambience.d("m", (Object)((Object)pl), (long)5282786576782882370L, (long)l);
                            }
                            this.I.j(jk2.c());
                            yo.e(true);
                        }
                        catch (Pl pl) {
                            throw Ambience.d("m", (Object)((Object)pl), (long)5282786576782882370L, (long)l);
                        }
                    }
                    l7 = l72;
                }
                try {
                    if (l7 == L7.k) {
                        this.I.c(jk2.c());
                        yo.e(true);
                    }
                }
                catch (Pl pl) {
                    throw Ambience.d("m", (Object)((Object)pl), (long)5282786576782882370L, (long)l);
                }
                return;
            }
            di = di2;
        }
        try {
            if (di instanceof Vu) {
                this.I.v();
            }
        }
        catch (Pl pl) {
            throw Ambience.d("m", (Object)((Object)pl), (long)5282786576782882370L, (long)l);
        }
    }

    public long K() {
         

















        throw new IllegalStateException("Decompilation failed");
    }

    private long C(Object[] var1) {
        long var2 = (Long)var1[1];
        String[] var10000 = new String[0];
        LocalTime var6 = LocalTime.now((ZoneId)var1[0]);
        int var7 = var6.getHour() * 0   + var6.getMinute();
        long var8 = Math.round(var7 / 1440.0 * 24000.0) + 0  ;
        String[] var5 = var10000;
        long var12 = var8;
        if (var5 == null) {
{
                long var10001 = 0  ;
                if (var2 < 6412497084010308000L) {
                    var8 %= var10001;
                    if (var8 >= 0L) {
                         ;
                    }

                    var12 = var8;
                }

                var8 = var12 + var10001;
            }

            var12 = var8;
        }

        return var12;
    }

    public bZ T() {
        return this.selectSetting;
    }

    public ri f() {
        return this.modeEntry;
    }

    public ri F() {
        return this.modeEntry2;
    }

    public AG u() {
        return this.colorSetting;
    }

    public AR R() {
        return this.F;
    }

    public AU E() {
        return this.w;
    }

    public bZ u() {
        return this.selectSetting2;
    }

    public ri M() {
        return this.modeEntry3;
    }

    public ri R() {
        return this.modeEntry4;
    }

    public bZ j() {
        return this.selectSetting3;
    }

    public ri U() {
        return this.modeEntry5;
    }

    public ri W() {
        return this.modeEntry6;
    }

    public ri G() {
        return this.modeEntry7;
    }

    public ri g() {
        return this.modeEntry8;
    }

    public ri E() {
        return this.modeEntry9;
    }

    public ri q() {
        return this.modeEntry10;
    }

    public ri u() {
        return this.modeEntry11;
    }

    public bN P() {
        return this.sliderSetting;
    }

    public AU x() {
        return this.X;
    }

    public bZ L() {
        return this.selectSetting4;
    }

    public ri m() {
        return this.modeEntry12;
    }

    public ri n() {
        return this.modeEntry13;
    }

    public ri p() {
        return this.modeEntry14;
    }

    public ri w() {
        return this.modeEntry15;
    }

    public AU w() {
        return this.l;
    }

    public bZ P() {
        return this.selectSetting5;
    }

    public ri e() {
        return this.modeEntry16;
    }

    public ri Y() {
        return this.modeEntry17;
    }

    public ri D() {
        return this.modeEntry18;
    }

    public AG v() {
        return this.colorSetting2;
    }

    public bJ X() {
        return this.sD;
    }

    public bN X() {
        return this.sliderSetting2;
    }

    public bN x() {
        return this.sliderSetting3;
    }

    public AQ H() {
        return this.modeSetting;
    }

    public AQ i() {
        return this.modeSetting2;
    }

    public AU y() {
        return this.G;
    }

    public e2 Q() {
        return this.I;
    }

    public List<Hz> m() {
        return this.S;
    }

    public jO c() {
        return this.f;
    }

    public long A() {
        return this.R;
    }

}

 




