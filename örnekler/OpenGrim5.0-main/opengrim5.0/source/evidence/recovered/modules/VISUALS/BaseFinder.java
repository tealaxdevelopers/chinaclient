 















package recovered.modules.visuals;

import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.OptionalLong;
import org.jspecify.annotations.Nullable;

public class BaseFinder extends xC implements F5 {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(BaseFinder.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(BaseFinder.class, site, args); }

    static vQ c;
    static vQ G;
    private final bu groupSetting;
    private final rR groupOption;
    private final rR groupOption2;
    private final rR groupOption3;
    private final rR groupOption4;
    private final rR groupOption5;
    private final rR groupOption6;
    private final bu groupSetting2;
    private final rR groupOption7;
    private final rR groupOption8;
    private final rR groupOption9;
    private final rR groupOption10;
    private final rR groupOption11;
    private final rR groupOption12;
    private final rR groupOption13;
    private final rR groupOption14;
    private final rR groupOption15;
    private final rR groupOption16;
    private final rR groupOption17;
    private final rR groupOption18;
    private final bF keybindSetting;
    private final bu groupSetting3;
    private final rR groupOption19;
    private final rR groupOption20;
    private final rR groupOption21;
    private final rR groupOption22;
    private final bu groupSetting4;
    private final rR groupOption23;
    private final rR groupOption24;
    private final rR groupOption25;
    private final bN sliderSetting;
    private final bN sliderSetting2;
    private final AQ modeSetting;
    private final AG colorSetting;
    private final AQ modeSetting2;
    private final AK L;
    private final Ah R;
    @Nullable
    private n5 I;
    private final WJ KillAura;
    private final cn WTap;
    private final H6 N;
    private final EnumSet<jw> hX;
    private final EnumSet<Sm> J;
    private final Cv Velocity;
    private final JU hn;
    private final Nz SpearDash;
    private final List<cY> M;
    private final List<W5> O;
    private final Pw<w> AutoStunSlam;
    private final Pw<m3> Criticals;
    private final ZE MaceSwap;
    private final sq z;
    private final Le u;
    private List<CFj> q;
    @Nullable
    private CFj AutoPearlCatch;
    @Nullable
    private CFj D;
    @Nullable
    private zY AutoWeb;
    private double s;
    private String h1;
    private boolean h8;
    private int S;

    public BaseFinder() {
        block4: {
            boolean bl;
            long l;
            block6: {
                block5: {
                    l = ab ^ 0x486520E0D5CDL;
                    long l2 = l ^ 0x7F3EBE49FC1EL;
                    super(eu.B((int)BaseFinder.b("r", (int)27662, (long)(0x25CBE485FF401BC8L ^ l)), (boolean)false, (zO)zO.Z));
                    int[] nArray = new int[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))];
                    nArray[0] = (int)BaseFinder.b("r", (int)15621, (long)(0x199A16DC0334AC8L ^ l));
                    nArray[1] = (int)BaseFinder.b("r", (int)22199, (long)(0x68C9A86E88BF210AL ^ l));
                    nArray[2] = (int)BaseFinder.b("r", (int)18100, (long)(0x6DD0761740C33122L ^ l));
                    nArray[3] = (int)BaseFinder.b("r", (int)8946, (long)(0x51A1C01EBF1CD557L ^ l));
                    nArray[4] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    nArray[5] = (int)BaseFinder.b("r", (int)16679, (long)(0x7949B26D2103B693L ^ l));
                    this.groupSetting = new bu((xr)this, N9.N((int[])nArray));
                    this.groupOption = new rR(this.groupSetting, N9.N((int[])new int[]{(int)BaseFinder.b("r", (int)20825, (long)(0x21AB4615506726D7L ^ l)), (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l)), (int)BaseFinder.b("r", (int)25688, (long)(0x6995D59186E613C7L ^ l)), (int)BaseFinder.b("r", (int)13152, (long)(0x68214E8D53CCC4C4L ^ l))})).O();
                    int[] nArray2 = new int[BaseFinder.b("r", (int)20009, (long)(0x35A366070736B984L ^ l))];
                    nArray2[0] = (int)BaseFinder.b("r", (int)4729, (long)(0x5F6D02043085E5F0L ^ l));
                    nArray2[1] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray2[2] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray2[3] = (int)BaseFinder.b("r", (int)4445, (long)(0x1C1CDDD9573266D5L ^ l));
                    nArray2[4] = (int)BaseFinder.b("r", (int)21383, (long)(0x3152D1FE3607A401L ^ l));
                    nArray2[5] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray2[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    nArray2[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    nArray2[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    this.groupOption2 = new rR(this.groupSetting, N9.N((int[])nArray2)).O();
                    int[] nArray3 = new int[BaseFinder.b("r", (int)12540, (long)(0x4CB8D124A9F0C76FL ^ l))];
                    nArray3[0] = (int)BaseFinder.b("r", (int)16269, (long)(0x4A1D338758694817L ^ l));
                    nArray3[1] = (int)BaseFinder.b("r", (int)24879, (long)(0x23DDDA73B5996AAL ^ l));
                    nArray3[2] = (int)BaseFinder.b("r", (int)12855, (long)(0x4215ACB5BD2345A5L ^ l));
                    nArray3[3] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray3[4] = (int)BaseFinder.b("r", (int)4445, (long)(0x1C1CDDD9573266D5L ^ l));
                    nArray3[5] = (int)BaseFinder.b("r", (int)8782, (long)(0x628B0A46C4725581L ^ l));
                    nArray3[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)11671, (long)(0x4EA7A5E9AEF95A5DL ^ l));
                    nArray3[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)5562, (long)(0x4E7A550483296208L ^ l));
                    nArray3[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray3[BaseFinder.b("r", (int)20009, (long)(0x35A366070736B984L ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    this.groupOption3 = new rR(this.groupSetting, N9.N((int[])nArray3)).O();
                    this.groupOption4 = new rR(this.groupSetting, N9.N((int[])new int[]{(int)BaseFinder.b("r", (int)8782, (long)(0x628B0A46C4725581L ^ l)), (int)BaseFinder.b("r", (int)11671, (long)(0x4EA7A5E9AEF95A5DL ^ l)), (int)BaseFinder.b("r", (int)5562, (long)(0x4E7A550483296208L ^ l)), (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l)), (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l))}));
                    int[] nArray4 = new int[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))];
                    nArray4[0] = (int)BaseFinder.b("r", (int)12279, (long)(0x51A05F109C3FD856L ^ l));
                    nArray4[1] = (int)BaseFinder.b("r", (int)7496, (long)(0x733FB86B705A6AE6L ^ l));
                    nArray4[2] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray4[3] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    nArray4[4] = (int)BaseFinder.b("r", (int)16679, (long)(0x7949B26D2103B693L ^ l));
                    nArray4[5] = (int)BaseFinder.b("r", (int)8422, (long)(0x4989A1E8E107577DL ^ l));
                    nArray4[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    nArray4[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    this.groupOption5 = new rR(this.groupSetting, N9.N((int[])nArray4)).O();
                    this.groupOption6 = new rR(this.groupSetting, N9.N((int[])new int[]{(int)BaseFinder.b("r", (int)27795, (long)(0x495752852C431B54L ^ l)), (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l)), (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l)), (int)BaseFinder.b("r", (int)7496, (long)(0x733FB86B705A6AE6L ^ l)), (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l))})).O();
                    int[] nArray5 = new int[BaseFinder.b("r", (int)23493, (long)(0x3DDC4F779401AC0BL ^ l))];
                    nArray5[0] = (int)BaseFinder.b("r", (int)32495, (long)(0x3A0EAB6AB602096FL ^ l));
                    nArray5[1] = (int)BaseFinder.b("r", (int)25688, (long)(0x6995D59186E613C7L ^ l));
                    nArray5[2] = (int)BaseFinder.b("r", (int)24879, (long)(0x23DDDA73B5996AAL ^ l));
                    nArray5[3] = (int)BaseFinder.b("r", (int)30781, (long)(0x6142A6620B5A0F9BL ^ l));
                    nArray5[4] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray5[5] = (int)BaseFinder.b("r", (int)26799, (long)(0x5DD29D85D8949F67L ^ l));
                    nArray5[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)4445, (long)(0x1C1CDDD9573266D5L ^ l));
                    nArray5[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)4729, (long)(0x5F6D02043085E5F0L ^ l));
                    nArray5[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))] = (int)BaseFinder.b("r", (int)25688, (long)(0x6995D59186E613C7L ^ l));
                    nArray5[BaseFinder.b("r", (int)20009, (long)(0x35A366070736B984L ^ l))] = (int)BaseFinder.b("r", (int)18100, (long)(0x6DD0761740C33122L ^ l));
                    nArray5[BaseFinder.b("r", (int)12540, (long)(0x4CB8D124A9F0C76FL ^ l))] = (int)BaseFinder.b("r", (int)30781, (long)(0x6142A6620B5A0F9BL ^ l));
                    nArray5[BaseFinder.b("r", (int)5844, (long)(0x3590F0D38D06164L ^ l))] = (int)BaseFinder.b("r", (int)3040, (long)(0x7827DC31B94BFC71L ^ l));
                    nArray5[BaseFinder.b("r", (int)13602, (long)(0x217AF226DA33C28DL ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    this.groupSetting2 = new bu((xr)this, N9.N((int[])nArray5));
                    int[] nArray6 = new int[BaseFinder.b("r", (int)12720, (long)(0x339679414C53463DL ^ l))];
                    nArray6[0] = (int)BaseFinder.b("r", (int)22022, (long)(0x2F188FA79D7FA1CFL ^ l));
                    nArray6[1] = (int)BaseFinder.b("r", (int)18100, (long)(0x6DD0761740C33122L ^ l));
                    nArray6[2] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    nArray6[3] = (int)BaseFinder.b("r", (int)24879, (long)(0x23DDDA73B5996AAL ^ l));
                    nArray6[4] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    nArray6[5] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray6[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)26799, (long)(0x5DD29D85D8949F67L ^ l));
                    nArray6[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)4445, (long)(0x1C1CDDD9573266D5L ^ l));
                    nArray6[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))] = (int)BaseFinder.b("r", (int)1934, (long)(0x148B2AEC1F997037L ^ l));
                    nArray6[BaseFinder.b("r", (int)20009, (long)(0x35A366070736B984L ^ l))] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray6[BaseFinder.b("r", (int)12540, (long)(0x4CB8D124A9F0C76FL ^ l))] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray6[BaseFinder.b("r", (int)5844, (long)(0x3590F0D38D06164L ^ l))] = (int)BaseFinder.b("r", (int)13152, (long)(0x68214E8D53CCC4C4L ^ l));
                    nArray6[BaseFinder.b("r", (int)13602, (long)(0x217AF226DA33C28DL ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    nArray6[BaseFinder.b("r", (int)23493, (long)(0x3DDC4F779401AC0BL ^ l))] = (int)BaseFinder.b("r", (int)25688, (long)(0x6995D59186E613C7L ^ l));
                    nArray6[BaseFinder.b("r", (int)15677, (long)(0x7EEC02ECDEE2CABEL ^ l))] = (int)BaseFinder.b("r", (int)24879, (long)(0x23DDDA73B5996AAL ^ l));
                    nArray6[BaseFinder.b("r", (int)6486, (long)(0x1C4D17650A1D6EF5L ^ l))] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    nArray6[BaseFinder.b("r", (int)17806, (long)(0x4AFDB8DFC778325EL ^ l))] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    this.groupOption7 = new rR(this.groupSetting2, N9.N((int[])nArray6)).O();
                    int[] nArray7 = new int[BaseFinder.b("r", (int)17806, (long)(0x4AFDB8DFC778325EL ^ l))];
                    nArray7[0] = (int)BaseFinder.b("r", (int)22022, (long)(0x2F188FA79D7FA1CFL ^ l));
                    nArray7[1] = (int)BaseFinder.b("r", (int)24879, (long)(0x23DDDA73B5996AAL ^ l));
                    nArray7[2] = (int)BaseFinder.b("r", (int)11671, (long)(0x4EA7A5E9AEF95A5DL ^ l));
                    nArray7[3] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    nArray7[4] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray7[5] = (int)BaseFinder.b("r", (int)26799, (long)(0x5DD29D85D8949F67L ^ l));
                    nArray7[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)4445, (long)(0x1C1CDDD9573266D5L ^ l));
                    nArray7[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)1934, (long)(0x148B2AEC1F997037L ^ l));
                    nArray7[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray7[BaseFinder.b("r", (int)20009, (long)(0x35A366070736B984L ^ l))] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray7[BaseFinder.b("r", (int)12540, (long)(0x4CB8D124A9F0C76FL ^ l))] = (int)BaseFinder.b("r", (int)13152, (long)(0x68214E8D53CCC4C4L ^ l));
                    nArray7[BaseFinder.b("r", (int)5844, (long)(0x3590F0D38D06164L ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    nArray7[BaseFinder.b("r", (int)13602, (long)(0x217AF226DA33C28DL ^ l))] = (int)BaseFinder.b("r", (int)25688, (long)(0x6995D59186E613C7L ^ l));
                    nArray7[BaseFinder.b("r", (int)23493, (long)(0x3DDC4F779401AC0BL ^ l))] = (int)BaseFinder.b("r", (int)24879, (long)(0x23DDDA73B5996AAL ^ l));
                    nArray7[BaseFinder.b("r", (int)15677, (long)(0x7EEC02ECDEE2CABEL ^ l))] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    nArray7[BaseFinder.b("r", (int)6486, (long)(0x1C4D17650A1D6EF5L ^ l))] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    this.groupOption8 = new rR(this.groupSetting2, N9.N((int[])nArray7)).O();
                    int[] nArray8 = new int[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))];
                    nArray8[0] = (int)BaseFinder.b("r", (int)4729, (long)(0x5F6D02043085E5F0L ^ l));
                    nArray8[1] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray8[2] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray8[3] = (int)BaseFinder.b("r", (int)16679, (long)(0x7949B26D2103B693L ^ l));
                    nArray8[4] = (int)BaseFinder.b("r", (int)11671, (long)(0x4EA7A5E9AEF95A5DL ^ l));
                    nArray8[5] = (int)BaseFinder.b("r", (int)12855, (long)(0x4215ACB5BD2345A5L ^ l));
                    nArray8[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray8[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    this.groupOption9 = new rR(this.groupSetting2, N9.N((int[])nArray8)).O();
                    int[] nArray9 = new int[BaseFinder.b("r", (int)15677, (long)(0x7EEC02ECDEE2CABEL ^ l))];
                    nArray9[0] = (int)BaseFinder.b("r", (int)16269, (long)(0x4A1D338758694817L ^ l));
                    nArray9[1] = (int)BaseFinder.b("r", (int)22199, (long)(0x68C9A86E88BF210AL ^ l));
                    nArray9[2] = (int)BaseFinder.b("r", (int)24879, (long)(0x23DDDA73B5996AAL ^ l));
                    nArray9[3] = (int)BaseFinder.b("r", (int)23942, (long)(0xC743B72E80E2A2CL ^ l));
                    nArray9[4] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    nArray9[5] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray9[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)26799, (long)(0x5DD29D85D8949F67L ^ l));
                    nArray9[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)4445, (long)(0x1C1CDDD9573266D5L ^ l));
                    nArray9[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))] = (int)BaseFinder.b("r", (int)4729, (long)(0x5F6D02043085E5F0L ^ l));
                    nArray9[BaseFinder.b("r", (int)20009, (long)(0x35A366070736B984L ^ l))] = (int)BaseFinder.b("r", (int)25688, (long)(0x6995D59186E613C7L ^ l));
                    nArray9[BaseFinder.b("r", (int)12540, (long)(0x4CB8D124A9F0C76FL ^ l))] = (int)BaseFinder.b("r", (int)18100, (long)(0x6DD0761740C33122L ^ l));
                    nArray9[BaseFinder.b("r", (int)5844, (long)(0x3590F0D38D06164L ^ l))] = (int)BaseFinder.b("r", (int)30781, (long)(0x6142A6620B5A0F9BL ^ l));
                    nArray9[BaseFinder.b("r", (int)13602, (long)(0x217AF226DA33C28DL ^ l))] = (int)BaseFinder.b("r", (int)3040, (long)(0x7827DC31B94BFC71L ^ l));
                    nArray9[BaseFinder.b("r", (int)23493, (long)(0x3DDC4F779401AC0BL ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    this.groupOption10 = new rR(this.groupSetting2, N9.N((int[])nArray9)).O();
                    int[] nArray10 = new int[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))];
                    nArray10[0] = (int)BaseFinder.b("r", (int)27795, (long)(0x495752852C431B54L ^ l));
                    nArray10[1] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    nArray10[2] = (int)BaseFinder.b("r", (int)18100, (long)(0x6DD0761740C33122L ^ l));
                    nArray10[3] = (int)BaseFinder.b("r", (int)22199, (long)(0x68C9A86E88BF210AL ^ l));
                    nArray10[4] = (int)BaseFinder.b("r", (int)24879, (long)(0x23DDDA73B5996AAL ^ l));
                    nArray10[5] = (int)BaseFinder.b("r", (int)29101, (long)(0xE999E99D7A1866EL ^ l));
                    nArray10[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    this.groupOption11 = new rR(this.groupSetting2, N9.N((int[])nArray10)).O();
                    int[] nArray11 = new int[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))];
                    nArray11[0] = (int)BaseFinder.b("r", (int)22022, (long)(0x2F188FA79D7FA1CFL ^ l));
                    nArray11[1] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray11[2] = (int)BaseFinder.b("r", (int)26799, (long)(0x5DD29D85D8949F67L ^ l));
                    nArray11[3] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    nArray11[4] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    nArray11[5] = (int)BaseFinder.b("r", (int)18100, (long)(0x6DD0761740C33122L ^ l));
                    nArray11[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)5562, (long)(0x4E7A550483296208L ^ l));
                    nArray11[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    this.groupOption12 = new rR(this.groupSetting2, N9.N((int[])nArray11)).O();
                    int[] nArray12 = new int[BaseFinder.b("r", (int)17806, (long)(0x4AFDB8DFC778325EL ^ l))];
                    nArray12[0] = (int)BaseFinder.b("r", (int)1934, (long)(0x148B2AEC1F997037L ^ l));
                    nArray12[1] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray12[2] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray12[3] = (int)BaseFinder.b("r", (int)13152, (long)(0x68214E8D53CCC4C4L ^ l));
                    nArray12[4] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    nArray12[5] = (int)BaseFinder.b("r", (int)25688, (long)(0x6995D59186E613C7L ^ l));
                    nArray12[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)24879, (long)(0x23DDDA73B5996AAL ^ l));
                    nArray12[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    nArray12[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray12[BaseFinder.b("r", (int)20009, (long)(0x35A366070736B984L ^ l))] = (int)BaseFinder.b("r", (int)4445, (long)(0x1C1CDDD9573266D5L ^ l));
                    nArray12[BaseFinder.b("r", (int)12540, (long)(0x4CB8D124A9F0C76FL ^ l))] = (int)BaseFinder.b("r", (int)4729, (long)(0x5F6D02043085E5F0L ^ l));
                    nArray12[BaseFinder.b("r", (int)5844, (long)(0x3590F0D38D06164L ^ l))] = (int)BaseFinder.b("r", (int)22199, (long)(0x68C9A86E88BF210AL ^ l));
                    nArray12[BaseFinder.b("r", (int)13602, (long)(0x217AF226DA33C28DL ^ l))] = (int)BaseFinder.b("r", (int)11671, (long)(0x4EA7A5E9AEF95A5DL ^ l));
                    nArray12[BaseFinder.b("r", (int)23493, (long)(0x3DDC4F779401AC0BL ^ l))] = (int)BaseFinder.b("r", (int)30781, (long)(0x6142A6620B5A0F9BL ^ l));
                    nArray12[BaseFinder.b("r", (int)15677, (long)(0x7EEC02ECDEE2CABEL ^ l))] = (int)BaseFinder.b("r", (int)3040, (long)(0x7827DC31B94BFC71L ^ l));
                    nArray12[BaseFinder.b("r", (int)6486, (long)(0x1C4D17650A1D6EF5L ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    this.groupOption13 = new rR(this.groupSetting2, N9.N((int[])nArray12)).O();
                    int[] nArray13 = new int[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))];
                    nArray13[0] = (int)BaseFinder.b("r", (int)27795, (long)(0x495752852C431B54L ^ l));
                    nArray13[1] = (int)BaseFinder.b("r", (int)13152, (long)(0x68214E8D53CCC4C4L ^ l));
                    nArray13[2] = (int)BaseFinder.b("r", (int)24879, (long)(0x23DDDA73B5996AAL ^ l));
                    nArray13[3] = (int)BaseFinder.b("r", (int)8946, (long)(0x51A1C01EBF1CD557L ^ l));
                    nArray13[4] = (int)BaseFinder.b("r", (int)5562, (long)(0x4E7A550483296208L ^ l));
                    nArray13[5] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray13[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)22199, (long)(0x68C9A86E88BF210AL ^ l));
                    nArray13[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    this.groupOption14 = new rR(this.groupSetting2, N9.N((int[])nArray13)).O();
                    int[] nArray14 = new int[BaseFinder.b("r", (int)12540, (long)(0x4CB8D124A9F0C76FL ^ l))];
                    nArray14[0] = (int)BaseFinder.b("r", (int)1934, (long)(0x148B2AEC1F997037L ^ l));
                    nArray14[1] = (int)BaseFinder.b("r", (int)10902, (long)(0x549821D1FF415D17L ^ l));
                    nArray14[2] = (int)BaseFinder.b("r", (int)29101, (long)(0xE999E99D7A1866EL ^ l));
                    nArray14[3] = (int)BaseFinder.b("r", (int)4445, (long)(0x1C1CDDD9573266D5L ^ l));
                    nArray14[4] = (int)BaseFinder.b("r", (int)27795, (long)(0x495752852C431B54L ^ l));
                    nArray14[5] = (int)BaseFinder.b("r", (int)16679, (long)(0x7949B26D2103B693L ^ l));
                    nArray14[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)24879, (long)(0x23DDDA73B5996AAL ^ l));
                    nArray14[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)23942, (long)(0xC743B72E80E2A2CL ^ l));
                    nArray14[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    nArray14[BaseFinder.b("r", (int)20009, (long)(0x35A366070736B984L ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    this.groupOption15 = new rR(this.groupSetting2, N9.N((int[])nArray14)).O();
                    int[] nArray15 = new int[BaseFinder.b("r", (int)13602, (long)(0x217AF226DA33C28DL ^ l))];
                    nArray15[0] = (int)BaseFinder.b("r", (int)16269, (long)(0x4A1D338758694817L ^ l));
                    nArray15[1] = (int)BaseFinder.b("r", (int)18100, (long)(0x6DD0761740C33122L ^ l));
                    nArray15[2] = (int)BaseFinder.b("r", (int)2643, (long)(0x636310BB5388FDFBL ^ l));
                    nArray15[3] = (int)BaseFinder.b("r", (int)2643, (long)(0x636310BB5388FDFBL ^ l));
                    nArray15[4] = (int)BaseFinder.b("r", (int)25688, (long)(0x6995D59186E613C7L ^ l));
                    nArray15[5] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray15[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)4445, (long)(0x1C1CDDD9573266D5L ^ l));
                    nArray15[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)31719, (long)(0x4C5A755EF508C60L ^ l));
                    nArray15[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))] = (int)BaseFinder.b("r", (int)11671, (long)(0x4EA7A5E9AEF95A5DL ^ l));
                    nArray15[BaseFinder.b("r", (int)20009, (long)(0x35A366070736B984L ^ l))] = (int)BaseFinder.b("r", (int)5562, (long)(0x4E7A550483296208L ^ l));
                    nArray15[BaseFinder.b("r", (int)12540, (long)(0x4CB8D124A9F0C76FL ^ l))] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray15[BaseFinder.b("r", (int)5844, (long)(0x3590F0D38D06164L ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    this.groupOption16 = new rR(this.groupSetting2, N9.N((int[])nArray15)).O();
                    int[] nArray16 = new int[BaseFinder.b("r", (int)23493, (long)(0x3DDC4F779401AC0BL ^ l))];
                    nArray16[0] = (int)BaseFinder.b("r", (int)1934, (long)(0x148B2AEC1F997037L ^ l));
                    nArray16[1] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray16[2] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray16[3] = (int)BaseFinder.b("r", (int)13152, (long)(0x68214E8D53CCC4C4L ^ l));
                    nArray16[4] = (int)BaseFinder.b("r", (int)4445, (long)(0x1C1CDDD9573266D5L ^ l));
                    nArray16[5] = (int)BaseFinder.b("r", (int)3870, (long)(0x231D6189012778ADL ^ l));
                    nArray16[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)2643, (long)(0x636310BB5388FDFBL ^ l));
                    nArray16[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    nArray16[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))] = (int)BaseFinder.b("r", (int)11671, (long)(0x4EA7A5E9AEF95A5DL ^ l));
                    nArray16[BaseFinder.b("r", (int)20009, (long)(0x35A366070736B984L ^ l))] = (int)BaseFinder.b("r", (int)26799, (long)(0x5DD29D85D8949F67L ^ l));
                    nArray16[BaseFinder.b("r", (int)12540, (long)(0x4CB8D124A9F0C76FL ^ l))] = (int)BaseFinder.b("r", (int)11671, (long)(0x4EA7A5E9AEF95A5DL ^ l));
                    nArray16[BaseFinder.b("r", (int)5844, (long)(0x3590F0D38D06164L ^ l))] = (int)BaseFinder.b("r", (int)24879, (long)(0x23DDDA73B5996AAL ^ l));
                    nArray16[BaseFinder.b("r", (int)13602, (long)(0x217AF226DA33C28DL ^ l))] = (int)BaseFinder.b("r", (int)5562, (long)(0x4E7A550483296208L ^ l));
                    this.groupOption17 = new rR(this.groupSetting2, N9.N((int[])nArray16)).O();
                    int[] nArray17 = new int[BaseFinder.b("r", (int)5844, (long)(0x3590F0D38D06164L ^ l))];
                    nArray17[0] = (int)BaseFinder.b("r", (int)1934, (long)(0x148B2AEC1F997037L ^ l));
                    nArray17[1] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray17[2] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray17[3] = (int)BaseFinder.b("r", (int)13152, (long)(0x68214E8D53CCC4C4L ^ l));
                    nArray17[4] = (int)BaseFinder.b("r", (int)4445, (long)(0x1C1CDDD9573266D5L ^ l));
                    nArray17[5] = (int)BaseFinder.b("r", (int)27795, (long)(0x495752852C431B54L ^ l));
                    nArray17[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    nArray17[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)24879, (long)(0x23DDDA73B5996AAL ^ l));
                    nArray17[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))] = (int)BaseFinder.b("r", (int)11671, (long)(0x4EA7A5E9AEF95A5DL ^ l));
                    nArray17[BaseFinder.b("r", (int)20009, (long)(0x35A366070736B984L ^ l))] = (int)BaseFinder.b("r", (int)22199, (long)(0x68C9A86E88BF210AL ^ l));
                    nArray17[BaseFinder.b("r", (int)12540, (long)(0x4CB8D124A9F0C76FL ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    this.groupOption18 = new rR(this.groupSetting2, N9.N((int[])nArray17)).O();
                    this.keybindSetting = new bF((xr)this, N9.N((int[])new int[]{(int)BaseFinder.b("r", (int)27795, (long)(0x495752852C431B54L ^ l)), (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l)), (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l)), (int)BaseFinder.b("r", (int)26799, (long)(0x5DD29D85D8949F67L ^ l))})).M((int)BaseFinder.b("r", (int)4445, (long)(0x1C1CDDD9573266D5L ^ l))).F((String)((Object)BaseFinder.a("n", (int)19278, (long)(0x8D11F95A4309F99L ^ l))));
                    this.groupSetting3 = new bu((xr)this, N9.N((int[])new int[]{(int)BaseFinder.b("r", (int)3681, (long)(0x15E9E3FEA82BF9C3L ^ l)), (int)BaseFinder.b("r", (int)18100, (long)(0x6DD0761740C33122L ^ l)), (int)BaseFinder.b("r", (int)2643, (long)(0x636310BB5388FDFBL ^ l)), (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l))}));
                    int[] nArray18 = new int[BaseFinder.b("r", (int)12720, (long)(0x339679414C53463DL ^ l))];
                    nArray18[0] = (int)BaseFinder.b("r", (int)12133, (long)(0x41A9BD94F471D8CEL ^ l));
                    nArray18[1] = (int)BaseFinder.b("r", (int)24879, (long)(0x23DDDA73B5996AAL ^ l));
                    nArray18[2] = (int)BaseFinder.b("r", (int)5562, (long)(0x4E7A550483296208L ^ l));
                    nArray18[3] = (int)BaseFinder.b("r", (int)26799, (long)(0x5DD29D85D8949F67L ^ l));
                    nArray18[4] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray18[5] = (int)BaseFinder.b("r", (int)22199, (long)(0x68C9A86E88BF210AL ^ l));
                    nArray18[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)11671, (long)(0x4EA7A5E9AEF95A5DL ^ l));
                    nArray18[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)5562, (long)(0x4E7A550483296208L ^ l));
                    nArray18[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))] = (int)BaseFinder.b("r", (int)29101, (long)(0xE999E99D7A1866EL ^ l));
                    nArray18[BaseFinder.b("r", (int)20009, (long)(0x35A366070736B984L ^ l))] = (int)BaseFinder.b("r", (int)4445, (long)(0x1C1CDDD9573266D5L ^ l));
                    nArray18[BaseFinder.b("r", (int)12540, (long)(0x4CB8D124A9F0C76FL ^ l))] = (int)BaseFinder.b("r", (int)4500, (long)(0x3D2F6D07A8C4E600L ^ l));
                    nArray18[BaseFinder.b("r", (int)5844, (long)(0x3590F0D38D06164L ^ l))] = (int)BaseFinder.b("r", (int)22199, (long)(0x68C9A86E88BF210AL ^ l));
                    nArray18[BaseFinder.b("r", (int)13602, (long)(0x217AF226DA33C28DL ^ l))] = (int)BaseFinder.b("r", (int)24879, (long)(0x23DDDA73B5996AAL ^ l));
                    nArray18[BaseFinder.b("r", (int)23493, (long)(0x3DDC4F779401AC0BL ^ l))] = (int)BaseFinder.b("r", (int)26799, (long)(0x5DD29D85D8949F67L ^ l));
                    nArray18[BaseFinder.b("r", (int)15677, (long)(0x7EEC02ECDEE2CABEL ^ l))] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray18[BaseFinder.b("r", (int)6486, (long)(0x1C4D17650A1D6EF5L ^ l))] = (int)BaseFinder.b("r", (int)22199, (long)(0x68C9A86E88BF210AL ^ l));
                    nArray18[BaseFinder.b("r", (int)17806, (long)(0x4AFDB8DFC778325EL ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    this.groupOption19 = new rR(this.groupSetting3, N9.N((int[])nArray18)).O();
                    this.groupOption20 = new rR(this.groupSetting3, N9.N((int[])new int[]{(int)BaseFinder.b("r", (int)32495, (long)(0x3A0EAB6AB602096FL ^ l)), (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l)), (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l)), (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l))})).O();
                    int[] nArray19 = new int[BaseFinder.b("r", (int)12540, (long)(0x4CB8D124A9F0C76FL ^ l))];
                    nArray19[0] = (int)BaseFinder.b("r", (int)21383, (long)(0x3152D1FE3607A401L ^ l));
                    nArray19[1] = (int)BaseFinder.b("r", (int)24879, (long)(0x23DDDA73B5996AAL ^ l));
                    nArray19[2] = (int)BaseFinder.b("r", (int)7496, (long)(0x733FB86B705A6AE6L ^ l));
                    nArray19[3] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray19[4] = (int)BaseFinder.b("r", (int)26799, (long)(0x5DD29D85D8949F67L ^ l));
                    nArray19[5] = (int)BaseFinder.b("r", (int)4445, (long)(0x1C1CDDD9573266D5L ^ l));
                    nArray19[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)3681, (long)(0x15E9E3FEA82BF9C3L ^ l));
                    nArray19[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)18100, (long)(0x6DD0761740C33122L ^ l));
                    nArray19[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))] = (int)BaseFinder.b("r", (int)2643, (long)(0x636310BB5388FDFBL ^ l));
                    nArray19[BaseFinder.b("r", (int)20009, (long)(0x35A366070736B984L ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    this.groupOption21 = new rR(this.groupSetting3, N9.N((int[])nArray19)).O();
                    int[] nArray20 = new int[BaseFinder.b("r", (int)12540, (long)(0x4CB8D124A9F0C76FL ^ l))];
                    nArray20[0] = (int)BaseFinder.b("r", (int)3681, (long)(0x15E9E3FEA82BF9C3L ^ l));
                    nArray20[1] = (int)BaseFinder.b("r", (int)18100, (long)(0x6DD0761740C33122L ^ l));
                    nArray20[2] = (int)BaseFinder.b("r", (int)2643, (long)(0x636310BB5388FDFBL ^ l));
                    nArray20[3] = (int)BaseFinder.b("r", (int)4445, (long)(0x1C1CDDD9573266D5L ^ l));
                    nArray20[4] = (int)BaseFinder.b("r", (int)16269, (long)(0x4A1D338758694817L ^ l));
                    nArray20[5] = (int)BaseFinder.b("r", (int)22199, (long)(0x68C9A86E88BF210AL ^ l));
                    nArray20[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)18100, (long)(0x6DD0761740C33122L ^ l));
                    nArray20[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)8946, (long)(0x51A1C01EBF1CD557L ^ l));
                    nArray20[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))] = (int)BaseFinder.b("r", (int)26799, (long)(0x5DD29D85D8949F67L ^ l));
                    nArray20[BaseFinder.b("r", (int)20009, (long)(0x35A366070736B984L ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    this.groupOption22 = new rR(this.groupSetting3, N9.N((int[])nArray20)).O();
                    int[] nArray21 = new int[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))];
                    nArray21[0] = (int)BaseFinder.b("r", (int)12279, (long)(0x51A05F109C3FD856L ^ l));
                    nArray21[1] = (int)BaseFinder.b("r", (int)30781, (long)(0x6142A6620B5A0F9BL ^ l));
                    nArray21[2] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    nArray21[3] = (int)BaseFinder.b("r", (int)11671, (long)(0x4EA7A5E9AEF95A5DL ^ l));
                    nArray21[4] = (int)BaseFinder.b("r", (int)12855, (long)(0x4215ACB5BD2345A5L ^ l));
                    nArray21[5] = (int)BaseFinder.b("r", (int)11671, (long)(0x4EA7A5E9AEF95A5DL ^ l));
                    nArray21[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    nArray21[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)8422, (long)(0x4989A1E8E107577DL ^ l));
                    this.groupSetting4 = new bu((xr)this, N9.N((int[])nArray21));
                    int[] nArray22 = new int[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))];
                    nArray22[0] = (int)BaseFinder.b("r", (int)32495, (long)(0x3A0EAB6AB602096FL ^ l));
                    nArray22[1] = (int)BaseFinder.b("r", (int)25688, (long)(0x6995D59186E613C7L ^ l));
                    nArray22[2] = (int)BaseFinder.b("r", (int)24879, (long)(0x23DDDA73B5996AAL ^ l));
                    nArray22[3] = (int)BaseFinder.b("r", (int)8422, (long)(0x4989A1E8E107577DL ^ l));
                    nArray22[4] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray22[5] = (int)BaseFinder.b("r", (int)22199, (long)(0x68C9A86E88BF210AL ^ l));
                    nArray22[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    this.groupOption23 = new rR(this.groupSetting4, N9.N((int[])nArray22)).O();
                    int[] nArray23 = new int[BaseFinder.b("r", (int)23493, (long)(0x3DDC4F779401AC0BL ^ l))];
                    nArray23[0] = (int)BaseFinder.b("r", (int)1934, (long)(0x148B2AEC1F997037L ^ l));
                    nArray23[1] = (int)BaseFinder.b("r", (int)22199, (long)(0x68C9A86E88BF210AL ^ l));
                    nArray23[2] = (int)BaseFinder.b("r", (int)18100, (long)(0x6DD0761740C33122L ^ l));
                    nArray23[3] = (int)BaseFinder.b("r", (int)13152, (long)(0x68214E8D53CCC4C4L ^ l));
                    nArray23[4] = (int)BaseFinder.b("r", (int)13152, (long)(0x68214E8D53CCC4C4L ^ l));
                    nArray23[5] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray23[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)26799, (long)(0x5DD29D85D8949F67L ^ l));
                    nArray23[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)4445, (long)(0x1C1CDDD9573266D5L ^ l));
                    nArray23[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))] = (int)BaseFinder.b("r", (int)10884, (long)(0x10E32C359CA75D24L ^ l));
                    nArray23[BaseFinder.b("r", (int)20009, (long)(0x35A366070736B984L ^ l))] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    nArray23[BaseFinder.b("r", (int)12540, (long)(0x4CB8D124A9F0C76FL ^ l))] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray23[BaseFinder.b("r", (int)5844, (long)(0x3590F0D38D06164L ^ l))] = (int)BaseFinder.b("r", (int)7496, (long)(0x733FB86B705A6AE6L ^ l));
                    nArray23[BaseFinder.b("r", (int)13602, (long)(0x217AF226DA33C28DL ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    this.groupOption24 = new rR(this.groupSetting4, N9.N((int[])nArray23)).O();
                    int[] nArray24 = new int[BaseFinder.b("r", (int)23493, (long)(0x3DDC4F779401AC0BL ^ l))];
                    nArray24[0] = (int)BaseFinder.b("r", (int)31719, (long)(0x4C5A755EF508C60L ^ l));
                    nArray24[1] = (int)BaseFinder.b("r", (int)11671, (long)(0x4EA7A5E9AEF95A5DL ^ l));
                    nArray24[2] = (int)BaseFinder.b("r", (int)12855, (long)(0x4215ACB5BD2345A5L ^ l));
                    nArray24[3] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray24[4] = (int)BaseFinder.b("r", (int)4445, (long)(0x1C1CDDD9573266D5L ^ l));
                    nArray24[5] = (int)BaseFinder.b("r", (int)12279, (long)(0x51A05F109C3FD856L ^ l));
                    nArray24[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)30781, (long)(0x6142A6620B5A0F9BL ^ l));
                    nArray24[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    nArray24[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))] = (int)BaseFinder.b("r", (int)11671, (long)(0x4EA7A5E9AEF95A5DL ^ l));
                    nArray24[BaseFinder.b("r", (int)20009, (long)(0x35A366070736B984L ^ l))] = (int)BaseFinder.b("r", (int)12855, (long)(0x4215ACB5BD2345A5L ^ l));
                    nArray24[BaseFinder.b("r", (int)12540, (long)(0x4CB8D124A9F0C76FL ^ l))] = (int)BaseFinder.b("r", (int)11671, (long)(0x4EA7A5E9AEF95A5DL ^ l));
                    nArray24[BaseFinder.b("r", (int)5844, (long)(0x3590F0D38D06164L ^ l))] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    nArray24[BaseFinder.b("r", (int)13602, (long)(0x217AF226DA33C28DL ^ l))] = (int)BaseFinder.b("r", (int)8422, (long)(0x4989A1E8E107577DL ^ l));
                    this.groupOption25 = new rR(this.groupSetting4, N9.N((int[])nArray24));
                    int[] nArray25 = new int[BaseFinder.b("r", (int)5844, (long)(0x3590F0D38D06164L ^ l))];
                    nArray25[0] = (int)BaseFinder.b("r", (int)27795, (long)(0x495752852C431B54L ^ l));
                    nArray25[1] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray25[2] = (int)BaseFinder.b("r", (int)5562, (long)(0x4E7A550483296208L ^ l));
                    nArray25[3] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    nArray25[4] = (int)BaseFinder.b("r", (int)11671, (long)(0x4EA7A5E9AEF95A5DL ^ l));
                    nArray25[5] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    nArray25[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)11671, (long)(0x4EA7A5E9AEF95A5DL ^ l));
                    nArray25[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)12855, (long)(0x4215ACB5BD2345A5L ^ l));
                    nArray25[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))] = (int)BaseFinder.b("r", (int)11671, (long)(0x4EA7A5E9AEF95A5DL ^ l));
                    nArray25[BaseFinder.b("r", (int)20009, (long)(0x35A366070736B984L ^ l))] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    nArray25[BaseFinder.b("r", (int)12540, (long)(0x4CB8D124A9F0C76FL ^ l))] = (int)BaseFinder.b("r", (int)8422, (long)(0x4989A1E8E107577DL ^ l));
                    this.sliderSetting = new bN((xr)this, N9.N((int[])nArray25)).N(1.0).j(1.0).B(60.0).F(8.0);
                    this.sliderSetting2 = new bN((xr)this, N9.N((int[])new int[]{(int)BaseFinder.b("r", (int)22022, (long)(0x2F188FA79D7FA1CFL ^ l)), (int)BaseFinder.b("r", (int)24879, (long)(0x23DDDA73B5996AAL ^ l)), (int)BaseFinder.b("r", (int)5562, (long)(0x4E7A550483296208L ^ l)), (int)BaseFinder.b("r", (int)29101, (long)(0xE999E99D7A1866EL ^ l)), (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l))})).N(1.0).j(4.0).B(64.0).F(32.0).P((String)((Object)BaseFinder.a("n", (int)24991, (long)(0x73BF39DD4FE0B54BL ^ l))));
                    int[] nArray26 = new int[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))];
                    nArray26[0] = (int)BaseFinder.b("r", (int)3681, (long)(0x15E9E3FEA82BF9C3L ^ l));
                    nArray26[1] = (int)BaseFinder.b("r", (int)24879, (long)(0x23DDDA73B5996AAL ^ l));
                    nArray26[2] = (int)BaseFinder.b("r", (int)22199, (long)(0x68C9A86E88BF210AL ^ l));
                    nArray26[3] = (int)BaseFinder.b("r", (int)3040, (long)(0x7827DC31B94BFC71L ^ l));
                    nArray26[4] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray26[5] = (int)BaseFinder.b("r", (int)22199, (long)(0x68C9A86E88BF210AL ^ l));
                    nArray26[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    this.modeSetting = (AQ)new AQ((xr)this, N9.N((int[])nArray26)).A((Object)true);
                    int[] nArray27 = new int[BaseFinder.b("r", (int)13602, (long)(0x217AF226DA33C28DL ^ l))];
                    nArray27[0] = (int)BaseFinder.b("r", (int)3681, (long)(0x15E9E3FEA82BF9C3L ^ l));
                    nArray27[1] = (int)BaseFinder.b("r", (int)24879, (long)(0x23DDDA73B5996AAL ^ l));
                    nArray27[2] = (int)BaseFinder.b("r", (int)22199, (long)(0x68C9A86E88BF210AL ^ l));
                    nArray27[3] = (int)BaseFinder.b("r", (int)3040, (long)(0x7827DC31B94BFC71L ^ l));
                    nArray27[4] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray27[5] = (int)BaseFinder.b("r", (int)22199, (long)(0x68C9A86E88BF210AL ^ l));
                    nArray27[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)4445, (long)(0x1C1CDDD9573266D5L ^ l));
                    nArray27[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))] = (int)BaseFinder.b("r", (int)16269, (long)(0x4A1D338758694817L ^ l));
                    nArray27[BaseFinder.b("r", (int)21822, (long)(0x16D547449359A28BL ^ l))] = (int)BaseFinder.b("r", (int)18100, (long)(0x6DD0761740C33122L ^ l));
                    nArray27[BaseFinder.b("r", (int)20009, (long)(0x35A366070736B984L ^ l))] = (int)BaseFinder.b("r", (int)25688, (long)(0x6995D59186E613C7L ^ l));
                    nArray27[BaseFinder.b("r", (int)12540, (long)(0x4CB8D124A9F0C76FL ^ l))] = (int)BaseFinder.b("r", (int)18100, (long)(0x6DD0761740C33122L ^ l));
                    nArray27[BaseFinder.b("r", (int)5844, (long)(0x3590F0D38D06164L ^ l))] = (int)BaseFinder.b("r", (int)22199, (long)(0x68C9A86E88BF210AL ^ l));
                    this.colorSetting = (AG)new AG((xr)this, N9.N((int[])nArray27)).w(od.g((float)180.0f, (float)90.0f, (float)255.0f)).F(false).P(() -> ((AQ)this.modeSetting).f());
                    int[] nArray28 = new int[BaseFinder.b("r", (int)12818, (long)(0x7A5791BDA564C5BEL ^ l))];
                    nArray28[0] = (int)BaseFinder.b("r", (int)1934, (long)(0x148B2AEC1F997037L ^ l));
                    nArray28[1] = (int)BaseFinder.b("r", (int)21673, (long)(0x6D5E66BC6152313L ^ l));
                    nArray28[2] = (int)BaseFinder.b("r", (int)23322, (long)(0xA047A2B65602C9EL ^ l));
                    nArray28[3] = (int)BaseFinder.b("r", (int)24879, (long)(0x23DDDA73B5996AAL ^ l));
                    nArray28[4] = (int)BaseFinder.b("r", (int)11671, (long)(0x4EA7A5E9AEF95A5DL ^ l));
                    nArray28[5] = (int)BaseFinder.b("r", (int)25688, (long)(0x6995D59186E613C7L ^ l));
                    nArray28[BaseFinder.b("r", (int)29805, (long)(0x35CEAAB32A7903D1L ^ l))] = (int)BaseFinder.b("r", (int)3973, (long)(0x6503818A6C71F815L ^ l));
                    this.modeSetting2 = (AQ)new AQ((xr)this, N9.N((int[])nArray28)).A((Object)true);
                    this.L = (AK)new AK((xr)this, () -> this.R.Z().C()).P(true);
                    this.R = new Ah((xr)this, od.g((float)140.0f, (float)82.0f, (float)255.0f));
                    this.KillAura = new WJ();
                    this.WTap = new cn(this.KillAura);
                    this.N = new H6(arg_0 -> this.H(l2, arg_0));
                    this.hX = EnumSet.noneOf(jw.class);
                    this.J = EnumSet.noneOf(Sm.class);
                    this.Velocity = new Cv();
                    this.hn = new JU();
                    this.SpearDash = new Nz(2, (long)BaseFinder.c("a", (int)6914, (long)(0x48C0D4D065689F6L ^ l)));
                    this.M = new ArrayList<cY>();
                    this.O = new ArrayList<W5>();
                    this.AutoStunSlam = Pw.O((String)((Object)BaseFinder.a("n", (int)15037, (long)(0x3CFE23F60E91EE6DL ^ l))), (PC)Pi.k, w::new);
                    this.Criticals = Pw.x((String)((Object)BaseFinder.a("n", (int)23446, (long)(0x603136B354D00F49L ^ l))), (PC)P6.x, m3::new);
                    this.MaceSwap = new ZE();
                    this.z = new sq();
                    this.u = this.MaceSwap.s(0.0f);
                    this.q = List.of();
                    this.h1 = "";
                    CallSite callSite = BaseFinder.d("u", (long)-4570252086526423063L, (long)l);
                    try {
                        try {
                            if (callSite == null) break block4;
                            if (BaseFinder.d("u", (long)-4570225733699054459L, (long)l) == false) break block5;
                        }
                        catch (NumberFormatException numberFormatException) {
                            throw BaseFinder.d("u", (Object)numberFormatException, (long)-4570069615252307137L, (long)l);
                        }
                        bl = false;
                        break block6;
                    }
                    catch (NumberFormatException numberFormatException) {
                        throw BaseFinder.d("u", (Object)numberFormatException, (long)-4570069615252307137L, (long)l);
                    }
                }
                bl = true;
            }
            BaseFinder.d("u", (boolean)bl, (long)-4570150393228880858L, (long)l);
        }
    }

    public void R() {
        super.R();
        this.groupOption18(new Object[]{var3});
        _P.F().S(this.WTap);
        this.N.O(_P.F());
        this.S = 0  ;
    }

    public void W() {
        super.W();
        _P.F().t(this.WTap);
        this.N.k(_P.F());
        this.groupOption4(new Object[]{var3});
    }

    private void p(Object[] var1) {
        long var2 = (Long)var1[0];
        this.I = null;
        this.SpearDash.X();
        this.h8 = 0  ;
        this.S = 0  ;
        this.S(new Object[0]);
    }

    @EventHandler
    public void X(Y5 param1) {
        long l;
        long l2;
        block24: {
            BaseFinder u2;
            long l3;
            block22: {
                int n;
                CallSite callSite;
                long l4;
                long l5;
                long l6;
                block21: {
                    long l7;
                    block20: {
                        int n2;
                        long l8;
                        long l9;
                        long l10;
                        block18: {
                            block19: {
                                BaseFinder u22;
                                block16: {
                                    block17: {
                                        long l11 = l6 = ab ^ 0x4918285FEED7L;
                                        l5 = l11 ^ 0x4B633B337B07L;
                                        l2 = l11 ^ 0xD481A51CCF2L;
                                        l10 = l11 ^ 0x600E8C49E6E2L;
                                        l7 = l11 ^ 0x343D3E822C96L;
                                        l = l11 ^ 0x7B93895D3D1L;
                                        l4 = l11 ^ 0x1E9117188FB0L;
                                        l9 = l11 ^ 0x151CC87B191BL;
                                        l8 = l11 ^ 0x5BE8D4490D96L;
                                        l3 = l11 ^ 0x29B8C3517BEAL;
                                        callSite = BaseFinder.d("u", (long)-321670321500982029L, (long)l6);
                                        try {
                                            try {
                                                u22 = this;
                                                if (callSite != null) break block16;
                                                if (u22.k()) break block17;
                                            }
                                            catch (NumberFormatException numberFormatException) {
                                                throw BaseFinder.d("u", (Object)numberFormatException, (long)-321487746861647835L, (long)l6);
                                            }
                                            this.S(new Object[0]);
                                            return;
                                        }
                                        catch (NumberFormatException numberFormatException) {
                                            throw BaseFinder.d("u", (Object)numberFormatException, (long)-321487746861647835L, (long)l6);
                                        }
                                    }
                                    u22 = this;
                                }
                                try {
                                    int n3 = u22.S;
                                    n2 = n3;
                                    u22.S = n3 - 1;
                                    if (callSite != null) break block18;
                                    if (n2 > 0) break block19;
                                }
                                catch (NumberFormatException numberFormatException) {
                                    throw BaseFinder.d("u", (Object)numberFormatException, (long)-321487746861647835L, (long)l6);
                                }
                                n2 = 1;
                                break block18;
                            }
                            n2 = 0;
                        }
                        n = n2;
                        try {
                            try {
                                if (callSite != null) break block20;
                                if (n == 0) break block21;
                            }
                            catch (NumberFormatException numberFormatException) {
                                throw BaseFinder.d("u", (Object)numberFormatException, (long)-321487746861647835L, (long)l6);
                            }
                            this.S = (int)BaseFinder.b("r", (int)20937, (long)(0x36C6B5BAFB9A1D6DL ^ l6));
                            Object[] objectArray = new Object[1];
                            objectArray[0] = l10;
                            this.groupOption10(objectArray);
                            Object[] objectArray2 = new Object[1];
                            objectArray2[0] = l9;
                            this.groupOption7(objectArray2);
                            Object[] objectArray3 = new Object[1];
                            objectArray3[0] = l8;
                            this.Y(objectArray3);
                        }
                        catch (NumberFormatException numberFormatException) {
                            throw BaseFinder.d("u", (Object)numberFormatException, (long)-321487746861647835L, (long)l6);
                        }
                    }
                    Object[] objectArray = new Object[1];
                    objectArray[0] = l7;
                    this.modeSetting(objectArray);
                }
                CFj cFj = this.D;
                try {
                    block23: {
                        try {
                            try {
                                u2 = this;
                                if (callSite != null) break block22;
                                Object[] objectArray = new Object[1];
                                objectArray[0] = l4;
                                u2.D = this.groupOption13(objectArray);
                                if (n != 0) break block23;
                            }
                            catch (NumberFormatException numberFormatException) {
                                throw BaseFinder.d("u", (Object)numberFormatException, (long)-321487746861647835L, (long)l6);
                            }
                            Object[] objectArray = new Object[3];
                            objectArray[2] = l5;
                            objectArray[1] = this.D;
                            objectArray[0] = cFj;
                            if (BaseFinder.t(objectArray)) break block24;
                        }
                        catch (NumberFormatException numberFormatException) {
                            throw BaseFinder.d("u", (Object)numberFormatException, (long)-321487746861647835L, (long)l6);
                        }
                    }
                    u2 = this;
                }
                catch (NumberFormatException numberFormatException) {
                    throw BaseFinder.d("u", (Object)numberFormatException, (long)-321487746861647835L, (long)l6);
                }
            }
            Object[] objectArray = new Object[1];
            objectArray[0] = l3;
            u2.J(objectArray);
        }
        Object[] objectArray = new Object[1];
        objectArray[0] = l;
        this.groupOption20(objectArray);
        Object[] objectArray4 = new Object[1];
        objectArray4[0] = l2;
        this.groupOption16(objectArray4);
    }

    public double w() {
        return (Double)this.sliderSetting.f();
    }

    @EventHandler
    public void v(Ya var1) {
        this.groupOption4(new Object[]{var4});
    }

    @EventHandler
    public void G(Yr var1) {
        this.groupOption4(new Object[]{var4});
    }
    @Nullable
    public oD f(cC var1) {
        try {
            switch (wv.B[var1.ordinal()]) {
                case 1:
                    return oD.R;
            }
        } catch (NumberFormatException var2) {
            throw a(var2);
        }

        return null;
    }

    public void x(cC param1, J param2, Dw param3) {
        block22: {
            BaseFinder u2;
            CFj cFj;
            long l;
            block21: {
                Object object;
                block19: {
                    CallSite callSite;
                    block20: {
                        BaseFinder u22;
                        block17: {
                            block18: {
                                l = ab ^ 0x351F001FACB8L;
                                callSite = BaseFinder.d("u", (long)-5051263572464257380L, (long)l);
                                try {
                                    try {
                                        u22 = this;
                                        if (callSite != null) break block17;
                                        if (u22.k()) break block18;
                                    }
                                    catch (NumberFormatException numberFormatException) {
                                        throw BaseFinder.d("u", (Object)numberFormatException, (long)-5051168925737551286L, (long)l);
                                    }
                                    return;
                                }
                                catch (NumberFormatException numberFormatException) {
                                    throw BaseFinder.d("u", (Object)numberFormatException, (long)-5051168925737551286L, (long)l);
                                }
                            }
                            u22 = this;
                        }
                        cFj = u22.h4;
                        zY zY2 = this.AutoWeb;
                        pD pD2 = this.R.Z().C();
                        try {
                            try {
                                object = dw.U();
                                if (callSite != null) break block19;
                                BW.O((C0D)object, this.M, (long)this.MaceSwap.h(), (pD)pD2, (boolean)((Boolean)this.R.g().f()));
                                if (zY2 == null) break block20;
                            }
                            catch (NumberFormatException numberFormatException) {
                                throw BaseFinder.d("u", (Object)numberFormatException, (long)-5051168925737551286L, (long)l);
                            }
                            BW.x((C0D)dw.U(), (zY)zY2, (float)this.u.D(), (pD)pD2);
                        }
                        catch (NumberFormatException numberFormatException) {
                            throw BaseFinder.d("u", (Object)numberFormatException, (long)-5051168925737551286L, (long)l);
                        }
                    }
                    try {
                        u2 = this;
                        if (callSite != null) break block21;
                        object = u2.h.f();
                    }
                    catch (NumberFormatException numberFormatException) {
                        throw BaseFinder.d("u", (Object)numberFormatException, (long)-5051168925737551286L, (long)l);
                    }
                }
                try {
                    if (((Boolean)object).booleanValue()) {
                        BW.Y(this.O, (pD)this.colorSetting.C(), (pD)this.colorSetting.C(), (boolean)true, (boolean)true);
                    }
                }
                catch (NumberFormatException numberFormatException) {
                    throw BaseFinder.d("u", (Object)numberFormatException, (long)-5051168925737551286L, (long)l);
                }
                u2 = this;
            }
            try {
                try {
                    if (!u2.L.F() || cFj == null) break block22;
                }
                catch (NumberFormatException numberFormatException) {
                    throw BaseFinder.d("u", (Object)numberFormatException, (long)-5051168925737551286L, (long)l);
                }
                this.L.h(dw.U(), j.q(), List.of(new mz(cFj.I(), this.i(new Object[]{cFj}), cFj.g())));
            }
            catch (NumberFormatException numberFormatException) {
                throw BaseFinder.d("u", (Object)numberFormatException, (long)-5051168925737551286L, (long)l);
            }
        }
    }

    private void h(Object[] param1) {
         

















        throw new IllegalStateException("Decompilation failed");
    }

    private void l(@Nullable Object[] param1) {
        long l;
        long l2;
        CFj cFj;
        block4: {
            cFj = (CFj)objectArray[1];
            l2 = (Long)objectArray[0];
            l2 = ab ^ l2;
            l = aZ.P();
            try {
                try {
                    if (cFj != null && this.SpearDash.T(cFj.Qo(), cFj.QR(), l)) break block4;
                }
                catch (NumberFormatException numberFormatException) {
                    throw BaseFinder.d("u", (Object)numberFormatException, (long)6971464189694059283L, (long)l2);
                }
                return;
            }
            catch (NumberFormatException numberFormatException) {
                throw BaseFinder.d("u", (Object)numberFormatException, (long)6971464189694059283L, (long)l2);
            }
        }
        mz mz2 = new mz(cFj.I(), an.L.B().a(), cFj.g());
        this.I = new n5((String)((Object)BaseFinder.a("n", (int)10206, (long)(0x1B1A9A99B8A3D320L ^ l2))), mz2, l);
    }

    private void Z(Object[] param1) {
        block5: {
            BaseFinder u2;
            block4: {
                long l = (Long)objectArray[0];
                long l2 = (l = ab ^ l) ^ 0x5368B83C22E9L;
                int n = (int)(l2 >>> 32);
                int n2 = (int)(l2 << 32 >>> 48);
                int n3 = (int)(l2 << 48 >>> 48);
                CallSite callSite = BaseFinder.d("u", (long)-590467001148704588L, (long)l);
                this.hX.clear();
                Object[] objectArray2 = new Object[6];
                objectArray2[5] = n3;
                objectArray2[4] = jw.d;
                objectArray2[3] = (int)((char)n2);
                objectArray2[2] = this.groupOption;
                objectArray2[1] = this.hX;
                objectArray2[0] = n;
                BaseFinder.H(objectArray2);
                Object[] objectArray3 = new Object[6];
                objectArray3[5] = n3;
                objectArray3[4] = jw.v;
                objectArray3[3] = (int)((char)n2);
                objectArray3[2] = this.groupOption2;
                objectArray3[1] = this.hX;
                objectArray3[0] = n;
                BaseFinder.H(objectArray3);
                Object[] objectArray4 = new Object[6];
                objectArray4[5] = n3;
                objectArray4[4] = jw.M;
                objectArray4[3] = (int)((char)n2);
                objectArray4[2] = this.groupOption3;
                objectArray4[1] = this.hX;
                objectArray4[0] = n;
                BaseFinder.H(objectArray4);
                Object[] objectArray5 = new Object[6];
                objectArray5[5] = n3;
                objectArray5[4] = jw.S;
                objectArray5[3] = (int)((char)n2);
                objectArray5[2] = this.groupOption4;
                objectArray5[1] = this.hX;
                objectArray5[0] = n;
                BaseFinder.H(objectArray5);
                Object[] objectArray6 = new Object[6];
                objectArray6[5] = n3;
                objectArray6[4] = jw.H;
                objectArray6[3] = (int)((char)n2);
                objectArray6[2] = this.groupOption5;
                objectArray6[1] = this.hX;
                objectArray6[0] = n;
                BaseFinder.H(objectArray6);
                Object[] objectArray7 = new Object[6];
                objectArray7[5] = n3;
                objectArray7[4] = jw.y;
                objectArray7[3] = (int)((char)n2);
                objectArray7[2] = this.groupOption6;
                objectArray7[1] = this.hX;
                objectArray7[0] = n;
                BaseFinder.H(objectArray7);
                this.J.clear();
                Object[] objectArray8 = new Object[6];
                objectArray8[5] = n3;
                objectArray8[4] = Sm.m;
                objectArray8[3] = (int)((char)n2);
                objectArray8[2] = this.groupOption7;
                objectArray8[1] = this.J;
                objectArray8[0] = n;
                BaseFinder.H(objectArray8);
                Object[] objectArray9 = new Object[6];
                objectArray9[5] = n3;
                objectArray9[4] = Sm.a;
                objectArray9[3] = (int)((char)n2);
                objectArray9[2] = this.groupOption8;
                objectArray9[1] = this.J;
                objectArray9[0] = n;
                BaseFinder.H(objectArray9);
                Object[] objectArray10 = new Object[6];
                objectArray10[5] = n3;
                objectArray10[4] = Sm.A;
                objectArray10[3] = (int)((char)n2);
                objectArray10[2] = this.groupOption9;
                objectArray10[1] = this.J;
                objectArray10[0] = n;
                BaseFinder.H(objectArray10);
                Object[] objectArray11 = new Object[6];
                objectArray11[5] = n3;
                objectArray11[4] = Sm.U;
                objectArray11[3] = (int)((char)n2);
                objectArray11[2] = this.groupOption10;
                objectArray11[1] = this.J;
                objectArray11[0] = n;
                BaseFinder.H(objectArray11);
                Object[] objectArray12 = new Object[6];
                objectArray12[5] = n3;
                objectArray12[4] = Sm.G;
                objectArray12[3] = (int)((char)n2);
                objectArray12[2] = this.groupOption11;
                objectArray12[1] = this.J;
                objectArray12[0] = n;
                BaseFinder.H(objectArray12);
                Object[] objectArray13 = new Object[6];
                objectArray13[5] = n3;
                objectArray13[4] = Sm.N;
                objectArray13[3] = (int)((char)n2);
                objectArray13[2] = this.groupOption12;
                objectArray13[1] = this.J;
                objectArray13[0] = n;
                BaseFinder.H(objectArray13);
                Object[] objectArray14 = new Object[6];
                objectArray14[5] = n3;
                objectArray14[4] = Sm.o;
                objectArray14[3] = (int)((char)n2);
                objectArray14[2] = this.groupOption13;
                objectArray14[1] = this.J;
                objectArray14[0] = n;
                BaseFinder.H(objectArray14);
                Object[] objectArray15 = new Object[6];
                objectArray15[5] = n3;
                objectArray15[4] = Sm.d;
                objectArray15[3] = (int)((char)n2);
                objectArray15[2] = this.groupOption14;
                objectArray15[1] = this.J;
                objectArray15[0] = n;
                BaseFinder.H(objectArray15);
                CallSite callSite2 = callSite;
                try {
                    try {
                        Object[] objectArray16 = new Object[6];
                        objectArray16[5] = n3;
                        objectArray16[4] = Sm.t;
                        objectArray16[3] = (int)((char)n2);
                        objectArray16[2] = this.groupOption15;
                        objectArray16[1] = this.J;
                        objectArray16[0] = n;
                        BaseFinder.H(objectArray16);
                        Object[] objectArray17 = new Object[6];
                        objectArray17[5] = n3;
                        objectArray17[4] = Sm.z;
                        objectArray17[3] = (int)((char)n2);
                        objectArray17[2] = this.groupOption16;
                        objectArray17[1] = this.J;
                        objectArray17[0] = n;
                        BaseFinder.H(objectArray17);
                        Object[] objectArray18 = new Object[6];
                        objectArray18[5] = n3;
                        objectArray18[4] = Sm.l;
                        objectArray18[3] = (int)((char)n2);
                        objectArray18[2] = this.groupOption17;
                        objectArray18[1] = this.J;
                        objectArray18[0] = n;
                        BaseFinder.H(objectArray18);
                        Object[] objectArray19 = new Object[6];
                        objectArray19[5] = n3;
                        objectArray19[4] = Sm.F;
                        objectArray19[3] = (int)((char)n2);
                        objectArray19[2] = this.groupOption18;
                        objectArray19[1] = this.J;
                        objectArray19[0] = n;
                        BaseFinder.H(objectArray19);
                        u2 = this;
                        if (callSite2 != null) break block4;
                        Object[] objectArray20 = new Object[6];
                        objectArray20[5] = n3;
                        objectArray20[4] = Sm.c;
                        objectArray20[3] = (int)((char)n2);
                        objectArray20[2] = this.groupOption5;
                        objectArray20[1] = u2.J;
                        objectArray20[0] = n;
                        BaseFinder.H(objectArray20);
                        if (this.h1.isEmpty()) break block5;
                    }
                    catch (NumberFormatException numberFormatException) {
                        throw BaseFinder.d("u", (Object)numberFormatException, (long)-590297621202029470L, (long)l);
                    }
                    u2 = this;
                }
                catch (NumberFormatException numberFormatException) {
                    throw BaseFinder.d("u", (Object)numberFormatException, (long)-590297621202029470L, (long)l);
                }
            }
            u2.J.add(Sm.n);
        }
    }

    private void o(Object[] param1) {
         

















        throw new IllegalStateException("Decompilation failed");
    }

    private void a(Object[] var1) {
        long var2 = (Long)var1[0];
        this.h1 = (this.keybindSetting.f()).trim();
        this.h8 = 0  ;
        OptionalLong var6 = H(new Object[]{this.h1, var4});

        cn var10000;
        Re var10001;
{
            try {
                var10000 = this.WTap;
                if (var6.isPresent()) {
                    var10001 = new Re(var6.getAsLong());
                     ;
                }
            } catch (NumberFormatException var7) {
                throw N9.N( );
            }

            var10001 = null;
        }

        var10000.t(var10001);
    }

    private static OptionalLong H(Object[] param0) {
        String text = ((String) param0[0]).trim();
        if (text.isEmpty()) {
            return OptionalLong.empty();
        }
        try {
            return OptionalLong.of(Long.parseLong(text));
        } catch (NumberFormatException error) {
            return OptionalLong.of(text.hashCode());
        }
    }

    private void Y(Object[] param1) {
        block27: {
            long l = (Long)objectArray[0];
            long l2 = l = ab ^ l;
            long l3 = l2 ^ 0x2745C14DBDC8L;
            long l4 = l2 ^ 0x2CAFA46786BCL;
            CallSite callSite = BaseFinder.d("u", (long)-2070684341133710279L, (long)l);
            this.Velocity.X();
            this.hn.N();
            Iterator iterator = cB.u().X().iterator();
            CallSite callSite2 = callSite;
            while (iterator.hasNext()) {
                block31: {
                    SI sI;
                    M m;
                    block32: {
                        boolean bl;
                        SI sI2;
                        block30: {
                            BaseFinder u2;
                            block28: {
                                block29: {
                                    O3 o3 = (O3)iterator.next();
                                    sI2 = o3.S();
                                    m = sI2.M();
                                    if (callSite2 != null) break block27;
                                    Object[] objectArray2 = new Object[2];
                                    objectArray2[1] = l3;
                                    objectArray2[0] = sI2;
                                    C0x c0x = this.s(objectArray2);
                                    if (1L <= l) {
                                        try {
                                            if (c0x != null) {
                                                this.Velocity.q(m.X7(), m.XA(), c0x);
                                            }
                                        }
                                        catch (NumberFormatException numberFormatException) {
                                            throw BaseFinder.d("u", (Object)numberFormatException, (long)-2070642607346900753L, (long)l);
                                        }
                                    }
                                    try {
                                        try {
                                            try {
                                                try {
                                                    try {
                                                        try {
                                                            u2 = this;
                                                            if (callSite2 != null) break block28;
                                                            if (!u2.f.P()) break block29;
                                                        }
                                                        catch (NumberFormatException numberFormatException) {
                                                            throw BaseFinder.d("u", (Object)numberFormatException, (long)-2070642607346900753L, (long)l);
                                                        }
                                                        bl = sI2 instanceof zr;
                                                        if (callSite2 != null) break block30;
                                                    }
                                                    catch (NumberFormatException numberFormatException) {
                                                        throw BaseFinder.d("u", (Object)numberFormatException, (long)-2070642607346900753L, (long)l);
                                                    }
                                                    if (!bl) break block29;
                                                }
                                                catch (NumberFormatException numberFormatException) {
                                                    throw BaseFinder.d("u", (Object)numberFormatException, (long)-2070642607346900753L, (long)l);
                                                }
                                                bl = sI2 instanceof CEs;
                                                if (0L > l || callSite2 != null) break block30;
                                            }
                                            catch (NumberFormatException numberFormatException) {
                                                throw BaseFinder.d("u", (Object)numberFormatException, (long)-2070642607346900753L, (long)l);
                                            }
                                            if (bl) break block29;
                                        }
                                        catch (NumberFormatException numberFormatException) {
                                            throw BaseFinder.d("u", (Object)numberFormatException, (long)-2070642607346900753L, (long)l);
                                        }
                                        this.hn.A(m.X7(), m.XA());
                                    }
                                    catch (NumberFormatException numberFormatException) {
                                        throw BaseFinder.d("u", (Object)numberFormatException, (long)-2070642607346900753L, (long)l);
                                    }
                                }
                                u2 = this;
                            }
                            bl = u2.hJ.P();
                        }
                        try {
                            try {
                                try {
                                    if (!bl) break block31;
                                    sI = sI2;
                                    if (0L > l || callSite2 != null) break block32;
                                }
                                catch (NumberFormatException numberFormatException) {
                                    throw BaseFinder.d("u", (Object)numberFormatException, (long)-2070642607346900753L, (long)l);
                                }
                                if (sI.c() != li.L) break block31;
                            }
                            catch (NumberFormatException numberFormatException) {
                                throw BaseFinder.d("u", (Object)numberFormatException, (long)-2070642607346900753L, (long)l);
                            }
                            sI = sI2;
                        }
                        catch (NumberFormatException numberFormatException) {
                            throw BaseFinder.d("u", (Object)numberFormatException, (long)-2070642607346900753L, (long)l);
                        }
                    }
                    try {
                        if (sI.a() < 0.0) {
                            this.hn.F(m.X7(), m.XA());
                        }
                    }
                    catch (NumberFormatException numberFormatException) {
                        throw BaseFinder.d("u", (Object)numberFormatException, (long)-2070642607346900753L, (long)l);
                    }
                }
                if (callSite2 == null) continue;
            }
            this.hn.k(this.Velocity);
            if (6038031203515132190L > l) {
                this.N.l().O(aZ.P(), (n, n2, d72, d) -> {
                    block5: {
                        BaseFinder u2;
                        block4: {
                            long l2 = (l4 = ab ^ l4) ^ 0x904C6D84C2EL;
                            CallSite callSite = BaseFinder.d("u", (long)8116407693512245209L, (long)l4);
                            try {
                                try {
                                    u2 = this;
                                    if (callSite != null) break block4;
                                    if (!u2.H(l2, d72)) break block5;
                                }
                                catch (NumberFormatException numberFormatException) {
                                    throw BaseFinder.d("u", (Object)numberFormatException, (long)8116524328054764303L, (long)l4);
                                }
                                u2 = this;
                            }
                            catch (NumberFormatException numberFormatException) {
                                throw BaseFinder.d("u", (Object)numberFormatException, (long)8116524328054764303L, (long)l4);
                            }
                        }
                        u2.hc.q(n, n2, new C0x(CFr.n, d72.c(), 0, d));
                    }
                });
            }
        }
    }

    @Nullable
    private C0x s(Object[] param1) {
        block51: {
            block50: {
                block46: {
                    block47: {
                        block49: {
                            block48: {
                                block43: {
                                    block45: {
                                        block44: {
                                            block40: {
                                                block41: {
                                                    block42: {
                                                        local3_2 = (Long)local1_1[1];
                                                        local2_3 = (SI)local1_1[0];
                                                        local3_2 = BaseFinder.ab ^ local3_2;
                                                        local5_4 = BaseFinder.d("u", (long)5464922576832775341L, (long)local3_2);
                                                        try {
                                                            try {
                                                                try {
                                                                    try {
                                                                        v0 = this.groupOption19;
                                                                        if (local5_4 != null) break block40;
                                                                        if (!v0.P()) break block41;
                                                                    }
                                                                    catch (NumberFormatException v1) {
                                                                        throw BaseFinder.d("u", (Object)v1, (long)5465017224365279355L, (long)local3_2);
                                                                    }
                                                                    v2 = local2_3.c();
                                                                    if (local3_2 <= 0L || local5_4 != null) break block42;
                                                                }
                                                                catch (NumberFormatException v3) {
                                                                    throw BaseFinder.d("u", (Object)v3, (long)5465017224365279355L, (long)local3_2);
                                                                }
                                                                if (v2 != li.h) {
                                                                }

                                                            }
                                                            catch (NumberFormatException v4) {
                                                                throw BaseFinder.d("u", (Object)v4, (long)5465017224365279355L, (long)local3_2);
                                                            }
                                                            v2 = local2_3.c();
                                                        }
                                                        catch (NumberFormatException v5) {
                                                            throw BaseFinder.d("u", (Object)v5, (long)5465017224365279355L, (long)local3_2);
                                                        }
                                                    }
                                                    try {
                                                        if (v2 != li.c) break block41;

                                                        

                                                        return new C0x(CFr.b, (String)BaseFinder.a("n", (int)32649, (long)(7374595960903606302L ^ local3_2)), 1, 5.0);
                                                    }
                                                    catch (NumberFormatException v6) {
                                                        throw BaseFinder.d("u", (Object)v6, (long)5465017224365279355L, (long)local3_2);
                                                    }
                                                }
                                                v0 = this.groupOption20;
                                            }
                                            try {
                                                try {
                                                    try {
                                                        try {
                                                            v7 = v0.P();
                                                            if (2937614714042592122L <= local3_2 || local5_4 != null) break block43;
                                                            if (!v7) break block44;
                                                        }
                                                        catch (NumberFormatException v8) {
                                                            throw BaseFinder.d("u", (Object)v8, (long)5465017224365279355L, (long)local3_2);
                                                        }
                                                        v9 = local2_3;
                                                        if (local5_4 != null) break block45;
                                                    }
                                                    catch (NumberFormatException v10) {
                                                        throw BaseFinder.d("u", (Object)v10, (long)5465017224365279355L, (long)local3_2);
                                                    }
                                                    if (!(v9 instanceof zr)) break block44;
                                                }
                                                catch (NumberFormatException v11) {
                                                    throw BaseFinder.d("u", (Object)v11, (long)5465017224365279355L, (long)local3_2);
                                                }
                                                v9 = (zr)local2_3;
                                                if (local5_4 != null) break block45;
                                            }
                                            catch (NumberFormatException v12) {
                                                throw BaseFinder.d("u", (Object)v12, (long)5465017224365279355L, (long)local3_2);
                                            }
                                            local6_5 = v9;
                                            try {
                                                if (local6_5.Z()) {
                                                    return new C0x(CFr.b, (String)BaseFinder.a("n", (int)6422, (long)(5917205049032296067L ^ local3_2)), 1, 5.0);
                                                }
                                            }
                                            catch (NumberFormatException v13) {
                                                throw BaseFinder.d("u", (Object)v13, (long)5465017224365279355L, (long)local3_2);
                                            }
                                        }
                                        v9 = local2_3;
                                    }
                                    v7 = v9 instanceof CEs;
                                }
                                try {
                                    try {
                                        try {
                                            try {
                                                v14 = local5_4;
                                                if (0L < local3_2) {
                                                    if (v14 != null) break block46;
                                                    if (!v7) break block47;
                                                }

                                            }
                                            catch (NumberFormatException v15) {
                                                throw BaseFinder.d("u", (Object)v15, (long)5465017224365279355L, (long)local3_2);
                                            }
                                            if (!this.groupOption23.P()) break block48;
                                        }
                                        catch (NumberFormatException v16) {
                                            throw BaseFinder.d("u", (Object)v16, (long)5465017224365279355L, (long)local3_2);
                                        }
                                        if (local2_3 == an.L.B()) break block48;
                                    }
                                    catch (NumberFormatException v17) {
                                        throw BaseFinder.d("u", (Object)v17, (long)5465017224365279355L, (long)local3_2);
                                    }
                                    v18 = new C0x(CFr.n, (String)BaseFinder.a("n", (int)17584, (long)(8221996618949040929L ^ local3_2)), 1, 4.0);
                                    break block49;
                                }
                                catch (NumberFormatException v19) {
                                    throw BaseFinder.d("u", (Object)v19, (long)5465017224365279355L, (long)local3_2);
                                }
                            }
                            v18 = null;
                        }
                        return v18;
                    }
                    v7 = this.groupOption21.P();
                }
                try {
                    try {
                        v14 = local5_4;

                        

                        if (v14 != null) break block50;
                        if (!v7) break block51;
                    }
                    catch (NumberFormatException v20) {
                        throw BaseFinder.d("u", (Object)v20, (long)5465017224365279355L, (long)local3_2);
                    }
                    v7 = local2_3.T();
                }
                catch (NumberFormatException v21) {
                    throw BaseFinder.d("u", (Object)v21, (long)5465017224365279355L, (long)local3_2);
                }
            }
            try {
                if (v7) {
                    return new C0x(CFr.b, (String)BaseFinder.a("n", (int)19684, (long)(1336408482469417846L ^ local3_2)), 1, 3.0);
                }
            }
            catch (NumberFormatException v22) {
                throw BaseFinder.d("u", (Object)v22, (long)5465017224365279355L, (long)local3_2);
            }
        }
        return null;
    }
    private boolean H(long var1, d7 var3) {

        try {
            switch (wv.K[var3.ordinal()]) {
                case 1:
                case 2:
                case 3:
                case 4:
                case 5:
                    return this.groupOption25.P();
                case 6:
                case 7:
                    return false;
                default:
                    throw new MatchException(null, null);
            }
        } catch (NumberFormatException var4) {
            throw N9.N( );
        }
    }

    @Nullable
    private CFj V(Object[] param1) {
        block37: {
            block31: {
                block29: {
                    block30: {
                        block28: {
                            local2_2 = (Long)local1_1[0];
                            local2_2 = BaseFinder.ab ^ local2_2;
                            local4_3 = BaseFinder.d("u", (long)7018075972164611615L, (long)local2_2);
                            v0 = local18_4 = ((Boolean)this.modeSetting2.f()).booleanValue();
                            try {
                                if (local4_3 != null) break block28;
                                if (v0 != 0) {
                                }

                            }
                            catch (NumberFormatException v1) {
                                throw BaseFinder.d("u", (Object)v1, (long)7018258574436278985L, (long)local2_2);
                            }
                            v2 = local18_4;
                            v3 = 27011;
                            v4 = 577049549888045006L;
                            v5 = local2_2;
                            if (local2_2 <= 0L) {}
                            local19_5 = v2 ^ BaseFinder.b("r", (int)v3, (long)(v4 ^ v5));
                            try {
                                if (local4_3 == null) break block29;

                                

                                v2 = local18_4;
                                v3 = 27974;
                                v4 = 6647461978153466741L;
                                v5 = local2_2;

                                

                                v0 = v2 ^ BaseFinder.b("r", (int)v3, (long)(v4 ^ v5));
                            }
                            catch (NumberFormatException v6) {
                                throw BaseFinder.d("u", (Object)v6, (long)7018258574436278985L, (long)local2_2);
                            }
                        }
                        local19_5 = v0;
                        try {
                            if (local4_3 == null) break block29;

                            

                            while (true) {
                                v7 = this.q.isEmpty();
                                v8    = v7;
                                v9 = v7;
                                if (local4_3 != null) break block30;
                                if (1L > local2_2) break block31;
                                break;
                            }
                        }
                        catch (NumberFormatException v10) {
                            throw BaseFinder.d("u", (Object)v10, (long)7018258574436278985L, (long)local2_2);
                        }
                        local18_4 = v8   ;
                        if (local2_2 <= 1L) {}
                        if (v9 == 0) {}
                        v11 = local18_4;
                        v12    = (CallSite)30725;
                        if (1L >= local2_2) break block31;
                        local19_5 = v11 ^ BaseFinder.b("r", (int)v12   , (long)(1233520618921406001L ^ local2_2));
                        try {
                            if (local4_3 == null) break block29;

                            

                            v9 = local18_4;

                            

                            v8    = (int)BaseFinder.b("r", (int)10119, (long)(1235407918041264598L ^ local2_2));
                        }
                        catch (NumberFormatException v13) {
                            throw BaseFinder.d("u", (Object)v13, (long)7018258574436278985L, (long)local2_2);
                        }
                    }
                    v14 = v9 ^ v8   ;
                    if (local2_2 >= 1L) {
                        local19_5 = v14;
                        if (local4_3 != null) {
                            return null;
                        } else {

                        }
                    }
                    break block37;
                }
                v11 = local19_5 ^ local18_4;
                v12    = BaseFinder.b("r", (int)10119, (long)(1235407918041264598L ^ local2_2));
            }
            v14 = v11 ^ v12   ;
        }
        switch (v14) {
            case 2: {
                continue;
            }
            case 1:
            case 3: {
                return null;
            }
            case 0: {
                local5_6 = ia.N().R();
                local6_7 = local5_6.E();
                local7_8 = local5_6.I();
                local8_9 = this.D;
                local9_10 = null;
                local10_11 = 1.7976931348623157E308;
                local12_12 = this.q.iterator();
                break;
            }
            default: {
                throw null;
            }
        }
        while (local12_12.hasNext()) {
            block36: {
                block35: {
                    block34: {
                        block33: {
                            block32: {
                                v15 = local12_12.next();
                                if (local4_3 != null) return v15;
                                local13_13 = v15;
                                local14_14 = vU.N((mz)local6_7, (mz)local7_8, (double)local13_13.I(), (double)this.i(new Object[]{local13_13}), (double)local13_13.g());
                                try {
                                    v16 = local8_9;
                                    if (local2_2 < 1L || local4_3 != null) break block32;
                                    if (v16 == null) break block33;
                                }
                                catch (NumberFormatException v17) {
                                    throw BaseFinder.d("u", (Object)v17, (long)7018258574436278985L, (long)local2_2);
                                }
                                v16 = local13_13;
                            }
                            try {
                                if (v16.F() != local8_9.F()) break block33;
                                v18 = 1.5;
                                break block34;
                            }
                            catch (NumberFormatException v19) {
                                throw BaseFinder.d("u", (Object)v19, (long)7018258574436278985L, (long)local2_2);
                            }
                        }
                        v18 = 1.0;
                    }
                    local16_15 = v18;
                    try {
                        try {
                            v20 = local14_14;
                            if (local2_2 < 0L || local4_3 != null) break block35;
                            if (!(v20 <= local16_15)) break block36;
                        }
                        catch (NumberFormatException v21) {
                            throw BaseFinder.d("u", (Object)v21, (long)7018258574436278985L, (long)local2_2);
                        }
                        v20 = local14_14;
                    }
                    catch (NumberFormatException v22) {
                        throw BaseFinder.d("u", (Object)v22, (long)7018258574436278985L, (long)local2_2);
                    }
                }
                try {
                    if (local4_3 != null || !(v20 < local10_11)) break block36;
                }
                catch (NumberFormatException v23) {
                    throw BaseFinder.d("u", (Object)v23, (long)7018258574436278985L, (long)local2_2);
                }
                local9_10 = local13_13;
                v20 = local10_11 = local14_14;
            }
            if (local4_3 == null) continue;
        }
        v15 = local9_10;
        return v15;
    }

    private double i(Object[] var1) {
        return this.R.S(this.s, this.KillAura.h(((CFj)var1[0]).F(), Math.floor(this.s)));
    }

    private void S(Object[] var1) {
        this.M.clear();
        this.z.P();
        this.O.clear();
        this.q = List.of();
        this.AutoPearlCatch = null;
        this.D = null;
        this.AutoWeb = null;
        this.u.I(0.0F);
        this.AutoStunSlam.A();
        this.Criticals.A();
    }
    private void J(Object[] var1) {
        long var2 = (Long)var1[0];
        String var10000 = "";
        CFj var7 = this.D;
        this.Criticals.f();
        Iterator var8 = this.q.iterator();
        String var6 = var10000;

while (true) {
            if (var8.hasNext()) {
                var10000 = var8.next();
            } else {
                var10000 = this.Criticals;
                if (1L <= var2) {
                    this.Criticals.L();
                    break;
                }
            }

            do {
                CFj var9 = (CFj)var10000;
                var10000 = var6;
                if (1L < var2) {
                    if (var6 != null) {
                        return;
                    }

                    var10000 = this.Criticals.W(var9.F(), new mz(var9.I(), this.i(new Object[]{var9}), var9.g()));
                }

                m3 var10 = (m3)var10000;
                var10.W.B(t(new Object[]{var9, var7, var4}));
                if (var6 == null) {
                    continue label28;
                }

                var10000 = this.Criticals;
            } while (1L > var2);

            this.Criticals.L();
            break;
        }
    }

    private void g(Object[] param1) {
        block29: {
            block28: {
                block27: {
                    block26: {
                        block24: {
                            block23: {
                                block21: {
                                    block22: {
                                        local2_2 = (Long)local1_1[0];
                                        local2_2 = BaseFinder.ab ^ local2_2;
                                        local5_3 = this.D;
                                        local4_4 = BaseFinder.d("u", (long)4396691645955715710L, (long)local2_2);
                                        try {
                                            try {
                                                v0 = local5_3;
                                                if (local4_4 != null) break block21;
                                                if (v0 != null) break block22;
                                            }
                                            catch (NumberFormatException v1) {
                                                throw BaseFinder.d("u", (Object)v1, (long)4396856655251275432L, (long)local2_2);
                                            }
                                            v2 = null;
                                            break block23;
                                        }
                                        catch (NumberFormatException v3) {
                                            throw BaseFinder.d("u", (Object)v3, (long)4396856655251275432L, (long)local2_2);
                                        }
                                    }
                                    v0 = local5_3;
                                }
                                v2 = local6_5 = v0.ib();
                            }
                            if (0L > local2_2) {}
                            try {
                                block25: {
                                    try {
                                        try {
                                            if (local4_4 != null) break block24;

                                            

                                            if (local5_3 == null) break block25;
                                        }
                                        catch (NumberFormatException v4) {
                                            throw BaseFinder.d("u", (Object)v4, (long)4396856655251275432L, (long)local2_2);
                                        }
                                        if (local6_5 != null) break block26;
                                    }
                                    catch (NumberFormatException v5) {
                                        throw BaseFinder.d("u", (Object)v5, (long)4396856655251275432L, (long)local2_2);
                                    }
                                }
                                this.u.s(0.0f, (t)BaseFinder.G);
                            }
                            catch (NumberFormatException v6) {
                                throw BaseFinder.d("u", (Object)v6, (long)4396856655251275432L, (long)local2_2);
                            }
                        }
                        return;
                    }
                    local7_6 = this.AutoWeb;
                    try {
                        v7 = local7_6;
                        if (local2_2 <= -3859077152658914859L || local4_4 != null) break block27;
                        if (v7 != null) {
                        }

                    }
                    catch (NumberFormatException v8) {
                        throw BaseFinder.d("u", (Object)v8, (long)4396856655251275432L, (long)local2_2);
                    }
                    v7 = local7_6;
                }
                try {
                    try {
                        v9 = v7.g_();
                        v10 = local5_3;
                        if (1L > local2_2 || local4_4 != null) break block28;
                        if (v9 == v10.Qo()) {
                        }

                    }
                    catch (NumberFormatException v11) {
                        throw BaseFinder.d("u", (Object)v11, (long)4396856655251275432L, (long)local2_2);
                    }
                    v9 = local7_6.g2();
                    v10 = local5_3;
                }
                catch (NumberFormatException v12) {
                    throw BaseFinder.d("u", (Object)v12, (long)4396856655251275432L, (long)local2_2);
                }
            }
            try {
                if (v9 == v10.QR()) break block29;

                

                this.u.I(0.0f);
            }
            catch (NumberFormatException v13) {
                throw BaseFinder.d("u", (Object)v13, (long)4396856655251275432L, (long)local2_2);
            }
        }
        local8_7 = this.i(new Object[]{local5_3});
        this.AutoWeb = new zY(local5_3.Qo(), local5_3.QR(), local8_7, Math.min((double)local6_5.H6(), local8_7), Math.max((double)local6_5.He() + 1.0, local8_7));
        this.u.s(1.0f, (t)BaseFinder.c);
    }

    private void d(Object[] param1) {
        CFj cFj;
        block4: {
            block5: {
                long l = (Long)objectArray[0];
                l = ab ^ l;
                CallSite callSite = BaseFinder.d("u", (long)2460976612739001693L, (long)l);
                cFj = this.D;
                try {
                    try {
                        if (callSite != null) break block4;
                        if (cFj != null) break block5;
                    }
                    catch (NumberFormatException numberFormatException) {
                        throw BaseFinder.d("u", (Object)numberFormatException, (long)2461163475885646219L, (long)l);
                    }
                    this.AutoStunSlam.A();
                    return;
                }
                catch (NumberFormatException numberFormatException) {
                    throw BaseFinder.d("u", (Object)numberFormatException, (long)2461163475885646219L, (long)l);
                }
            }
            this.AutoStunSlam.f();
        }
        w w2 = (w)this.AutoStunSlam.W(cFj.F(), new mz(cFj.I(), this.i(new Object[]{cFj}), cFj.g()));
        w2.v(cFj, an.L.B().f(), ((Double)this.sliderSetting.f()).doubleValue());
        this.AutoStunSlam.L();
    }

    private static boolean t(@Nullable Object[] param0) {
        boolean bl;
        block13: {
            block15: {
                CFj cFj;
                CallSite callSite;
                CFj cFj2;
                long l;
                block14: {
                    CFj cFj3;
                    block10: {
                        block11: {
                            block12: {
                                l = (Long)objectArray[2];
                                cFj2 = (CFj)objectArray[1];
                                cFj3 = (CFj)objectArray[0];
                                l = ab ^ l;
                                callSite = BaseFinder.d("u", (long)-7650943845513258328L, (long)l);
                                try {
                                    try {
                                        try {
                                            cFj = cFj3;
                                            if (callSite != null) break block10;
                                            if (cFj != null) break block11;
                                        }
                                        catch (NumberFormatException numberFormatException) {
                                            throw BaseFinder.d("u", (Object)numberFormatException, (long)-7650902118974957954L, (long)l);
                                        }
                                        if (cFj2 != null) break block12;
                                    }
                                    catch (NumberFormatException numberFormatException) {
                                        throw BaseFinder.d("u", (Object)numberFormatException, (long)-7650902118974957954L, (long)l);
                                    }
                                    bl = true;
                                    break block13;
                                }
                                catch (NumberFormatException numberFormatException) {
                                    throw BaseFinder.d("u", (Object)numberFormatException, (long)-7650902118974957954L, (long)l);
                                }
                            }
                            bl = false;
                            break block13;
                        }
                        cFj = cFj2;
                    }
                    try {
                        if (callSite != null) break block14;
                        if (cFj == null) break block15;
                    }
                    catch (NumberFormatException numberFormatException) {
                        throw BaseFinder.d("u", (Object)numberFormatException, (long)-7650902118974957954L, (long)l);
                    }
                    cFj = cFj3;
                }
                try {
                    long l2 = cFj.F() - cFj2.F();
                    bl = l2 == 0L ? 0 : (l2 < 0L ? -1 : 1);
                    if (callSite != null) break block13;
                    if (bl) break block15;
                }
                catch (NumberFormatException numberFormatException) {
                    throw BaseFinder.d("u", (Object)numberFormatException, (long)-7650902118974957954L, (long)l);
                }
                bl = true;
                break block13;
            }
            bl = false;
        }
        return bl;
    }

    private static void H(Object[] param0) {
        if (((rR) param0[2]).P()) {
            ((EnumSet) param0[1]).add(param0[4]);
        }
    }

    @Nullable
    public n5 P() {
        return this.I;
    }

    public List<CFj> p() {
        return this.q;
    }

    @Nullable
    public CFj D() {
        return this.D;
    }

}

 




