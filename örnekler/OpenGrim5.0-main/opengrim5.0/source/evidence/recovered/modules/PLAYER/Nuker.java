 










package recovered.modules.player;

import java.util.List;
import org.jspecify.annotations.Nullable;

 










public class Nuker extends xC implements F5 {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(Nuker.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(Nuker.class, site, args); }

     



     
    private final bA blockSet1;

     
    private final bZ mode1;

     
    private final ri option1;

     
    private final ri option2;

     
    private final ri option3;

     
    private final bN slider1;

     
    private final bN slider2;

     
    private final bN slider3;

     
    private final bN slider4;

     
    private final bN slider5;

     
    private final bN slider6;

     
    private final bN slider7;

     
    private final bN slider8;

     
    private final bZ mode2;

     
    private final ri option4;

     
    private final ri option5;

     
    private final ri option6;

     
    private final bE keybind1;

     
    private final bZ mode3;

     
    private final ri option7;

     
    private final ri option8;

     
    private final ri option9;

     
    private final bu group1;

     
    private final rR groupOption1;

     
    private final rR groupOption2;

     
    private final rR groupOption3;

     
    private final rR groupOption4;

     
    private final bu group2;

     
    private final rR groupOption5;

     
    private final rR groupOption6;

     
    private final AQ toggle1;

     
    private final AG color1;

     
    private final AG color2;

     
    private final AQ toggle2;

     
    private final AQ toggle3;

     



     
    private final AV component1;

     
    private final A5 component2;

     
    private final aZ timer1;

     
    private CNM state1;

     
    private Rp state2;

    public Nuker() {
        block4: {
            boolean bl;
            long l;
            block6: {
                block5: {
                    l = ab ^ 0x222C54078EF7L;
                    long l2 = l ^ 0xF64C6868921L;
                    super(eu.B((int)Nuker.b("c", (int)16261, (long)(0x78F080CC9F43FCC5L ^ l)), (boolean)false, (zO)zO.z));
                    int[] nArray = new int[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))];
                    nArray[0] = (int)Nuker.b("c", (int)19609, (long)(0x4DB05BA06F930FF5L ^ l));
                    nArray[1] = (int)Nuker.b("c", (int)4532, (long)(0x3959482CF88BD2EEL ^ l));
                    nArray[2] = (int)Nuker.b("c", (int)12654, (long)(0x1D04208185CBF205L ^ l));
                    nArray[3] = (int)Nuker.b("c", (int)16510, (long)(0x5B2AFFB105E7030FL ^ l));
                    nArray[4] = (int)Nuker.b("c", (int)23488, (long)(0x553040AE904F98A8L ^ l));
                    nArray[5] = (int)Nuker.b("c", (int)25812, (long)(0x4F23D406718227AAL ^ l));
                    this.blockSet1 = new bA((xr)this, N9.N((int[])nArray)).d(CFi.X);
                    this.mode1 = new bZ((xr)this, N9.N((int[])new int[]{(int)Nuker.b("c", (int)17803, (long)(0x1B3BC25C0D7E86C8L ^ l)), (int)Nuker.b("c", (int)5942, (long)(0x11607CF034865451L ^ l)), (int)Nuker.b("c", (int)5766, (long)(0x3088B8B5BB97D5D6L ^ l)), (int)Nuker.b("c", (int)4295, (long)(0x103647A3858538AL ^ l)), (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l))}));
                    CallSite callSite = Nuker.c("\u00c9", (long)-1051993073480613517L, (long)l);
                    try {
                        try {
                            int[] nArray2 = new int[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))];
                            nArray2[0] = (int)Nuker.b("c", (int)17803, (long)(0x1B3BC25C0D7E86C8L ^ l));
                            nArray2[1] = (int)Nuker.b("c", (int)4295, (long)(0x103647A3858538AL ^ l));
                            nArray2[2] = (int)Nuker.b("c", (int)5942, (long)(0x11607CF034865451L ^ l));
                            nArray2[3] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray2[4] = (int)Nuker.b("c", (int)12360, (long)(0x5DD22DBBE8C4733DL ^ l));
                            nArray2[5] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            this.option1 = new ri(this.mode1, N9.N((int[])nArray2));
                            int[] nArray3 = new int[Nuker.b("c", (int)23114, (long)(0x52A6D0B0B869192FL ^ l))];
                            nArray3[0] = (int)Nuker.b("c", (int)25444, (long)(0x15155D3FF5B7203BL ^ l));
                            nArray3[1] = (int)Nuker.b("c", (int)13071, (long)(0x28D62A6D545D7052L ^ l));
                            nArray3[2] = (int)Nuker.b("c", (int)1987, (long)(0x6E688182F17944B5L ^ l));
                            nArray3[3] = (int)Nuker.b("c", (int)23927, (long)(0x77AE7CD424591E0BL ^ l));
                            nArray3[4] = (int)Nuker.b("c", (int)12654, (long)(0x1D04208185CBF205L ^ l));
                            nArray3[5] = (int)Nuker.b("c", (int)12360, (long)(0x5DD22DBBE8C4733DL ^ l));
                            nArray3[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))] = (int)Nuker.b("c", (int)13280, (long)(0x4242A462C08EF0A1L ^ l));
                            nArray3[Nuker.b("c", (int)16047, (long)(0x268E3E9DBF95FDF8L ^ l))] = (int)Nuker.b("c", (int)6586, (long)(0x3FFDA6CD163CDAF1L ^ l));
                            nArray3[Nuker.b("c", (int)32633, (long)(0x34E720772FD0BC18L ^ l))] = (int)Nuker.b("c", (int)6322, (long)(0x3D908CE30AB2DBCAL ^ l));
                            nArray3[Nuker.b("c", (int)29936, (long)(0x29123009CEAE37B2L ^ l))] = (int)Nuker.b("c", (int)10953, (long)(0x789D63939702E9ABL ^ l));
                            nArray3[Nuker.b("c", (int)17214, (long)(0x4F2A89F21989005EL ^ l))] = (int)Nuker.b("c", (int)24028, (long)(0x11B8AE0F5C69E94L ^ l));
                            nArray3[Nuker.b("c", (int)475, (long)(0x721A0089FDA1C2ACL ^ l))] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            this.option2 = new ri(this.mode1, N9.N((int[])nArray3));
                            this.option3 = new ri(this.mode1, N9.N((int[])new int[]{(int)Nuker.b("c", (int)6322, (long)(0x3D908CE30AB2DBCAL ^ l)), (int)Nuker.b("c", (int)10953, (long)(0x789D63939702E9ABL ^ l)), (int)Nuker.b("c", (int)24028, (long)(0x11B8AE0F5C69E94L ^ l)), (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l))}));
                            this.slider1 = new bN((xr)this, N9.N((int[])new int[]{(int)Nuker.b("c", (int)3016, (long)(0xCFCC041CC0488FL ^ l)), (int)Nuker.b("c", (int)5766, (long)(0x3088B8B5BB97D5D6L ^ l)), (int)Nuker.b("c", (int)13071, (long)(0x28D62A6D545D7052L ^ l)), (int)Nuker.b("c", (int)17611, (long)(0x741A0D46F20B07B4L ^ l)), (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l))})).N(0.1).j(2.0).B(6.0).F(4.5).P((String)((Object)Nuker.a("n", (int)10308, (long)(0x1DCBE5D129565FCBL ^ l))));
                            this.slider2 = new bN((xr)this, N9.N((int[])new int[]{(int)Nuker.b("c", (int)25444, (long)(0x15155D3FF5B7203BL ^ l)), (int)Nuker.b("c", (int)4295, (long)(0x103647A3858538AL ^ l))})).N(1.0).j(0.0).B(6.0).F(1.0).P((String)((Object)Nuker.a("n", (int)10308, (long)(0x1DCBE5D129565FCBL ^ l))));
                            this.slider3 = new bN((xr)this, N9.N((int[])new int[]{(int)Nuker.b("c", (int)18728, (long)(0x28FCD3952AAB0A4CL ^ l)), (int)Nuker.b("c", (int)12654, (long)(0x1D04208185CBF205L ^ l)), (int)Nuker.b("c", (int)4825, (long)(0x459A21979AE7D1AAL ^ l)), (int)Nuker.b("c", (int)13071, (long)(0x28D62A6D545D7052L ^ l))})).N(1.0).j(0.0).B(6.0).F(1.0).P((String)((Object)Nuker.a("n", (int)10308, (long)(0x1DCBE5D129565FCBL ^ l))));
                            this.slider4 = new bN((xr)this, N9.N((int[])new int[]{(int)Nuker.b("c", (int)10614, (long)(0x2ADB38DD4E9DEA18L ^ l)), (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l)), (int)Nuker.b("c", (int)23927, (long)(0x77AE7CD424591E0BL ^ l)), (int)Nuker.b("c", (int)21322, (long)(0x79A23D5B86779004L ^ l))})).N(1.0).j(0.0).B(6.0).F(1.0).P((String)((Object)Nuker.a("n", (int)10308, (long)(0x1DCBE5D129565FCBL ^ l))));
                            this.slider5 = new bN((xr)this, N9.N((int[])new int[]{(int)Nuker.b("c", (int)3016, (long)(0xCFCC041CC0488FL ^ l)), (int)Nuker.b("c", (int)1987, (long)(0x6E688182F17944B5L ^ l)), (int)Nuker.b("c", (int)17611, (long)(0x741A0D46F20B07B4L ^ l)), (int)Nuker.b("c", (int)5942, (long)(0x11607CF034865451L ^ l)), (int)Nuker.b("c", (int)21322, (long)(0x79A23D5B86779004L ^ l))})).N(1.0).j(0.0).B(6.0).F(1.0).P((String)((Object)Nuker.a("n", (int)10308, (long)(0x1DCBE5D129565FCBL ^ l))));
                            int[] nArray4 = new int[Nuker.b("c", (int)16047, (long)(0x268E3E9DBF95FDF8L ^ l))];
                            nArray4[0] = (int)Nuker.b("c", (int)29466, (long)(0x1AE30E09C3E306EL ^ l));
                            nArray4[1] = (int)Nuker.b("c", (int)12654, (long)(0x1D04208185CBF205L ^ l));
                            nArray4[2] = (int)Nuker.b("c", (int)12360, (long)(0x5DD22DBBE8C4733DL ^ l));
                            nArray4[3] = (int)Nuker.b("c", (int)4825, (long)(0x459A21979AE7D1AAL ^ l));
                            nArray4[4] = (int)Nuker.b("c", (int)5766, (long)(0x3088B8B5BB97D5D6L ^ l));
                            nArray4[5] = (int)Nuker.b("c", (int)12360, (long)(0x5DD22DBBE8C4733DL ^ l));
                            nArray4[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))] = (int)Nuker.b("c", (int)10053, (long)(0x3EAF6495EA71641BL ^ l));
                            this.slider6 = new bN((xr)this, N9.N((int[])nArray4)).N(1.0).j(0.0).B(6.0).F(1.0).P((String)((Object)Nuker.a("n", (int)10308, (long)(0x1DCBE5D129565FCBL ^ l))));
                            this.slider7 = new bN((xr)this, N9.N((int[])new int[]{(int)Nuker.b("c", (int)19609, (long)(0x4DB05BA06F930FF5L ^ l)), (int)Nuker.b("c", (int)5766, (long)(0x3088B8B5BB97D5D6L ^ l)), (int)Nuker.b("c", (int)16510, (long)(0x5B2AFFB105E7030FL ^ l)), (int)Nuker.b("c", (int)23488, (long)(0x553040AE904F98A8L ^ l))})).N(1.0).j(0.0).B(6.0).F(1.0).P((String)((Object)Nuker.a("n", (int)10308, (long)(0x1DCBE5D129565FCBL ^ l))));
                            this.slider8 = new bN((xr)this, N9.N((int[])new int[]{(int)Nuker.b("c", (int)18728, (long)(0x28FCD3952AAB0A4CL ^ l)), (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l)), (int)Nuker.b("c", (int)4532, (long)(0x3959482CF88BD2EEL ^ l)), (int)Nuker.b("c", (int)5766, (long)(0x3088B8B5BB97D5D6L ^ l)), (int)Nuker.b("c", (int)8237, (long)(0x22976EE66342E361L ^ l))})).N(1.0).j(0.0).B(20.0).F(0.0).P((String)((Object)Nuker.a("n", (int)4832, (long)(0x4F36E8C53FE1E56EL ^ l))));
                            int[] nArray5 = new int[Nuker.b("c", (int)17372, (long)(0x7C1D5F36422A0099L ^ l))];
                            nArray5[0] = (int)Nuker.b("c", (int)19609, (long)(0x4DB05BA06F930FF5L ^ l));
                            nArray5[1] = (int)Nuker.b("c", (int)4532, (long)(0x3959482CF88BD2EEL ^ l));
                            nArray5[2] = (int)Nuker.b("c", (int)12654, (long)(0x1D04208185CBF205L ^ l));
                            nArray5[3] = (int)Nuker.b("c", (int)16510, (long)(0x5B2AFFB105E7030FL ^ l));
                            nArray5[4] = (int)Nuker.b("c", (int)23488, (long)(0x553040AE904F98A8L ^ l));
                            nArray5[5] = (int)Nuker.b("c", (int)6586, (long)(0x3FFDA6CD163CDAF1L ^ l));
                            nArray5[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))] = (int)Nuker.b("c", (int)23041, (long)(0x392BD851B7D41950L ^ l));
                            nArray5[Nuker.b("c", (int)16047, (long)(0x268E3E9DBF95FDF8L ^ l))] = (int)Nuker.b("c", (int)12654, (long)(0x1D04208185CBF205L ^ l));
                            nArray5[Nuker.b("c", (int)32633, (long)(0x34E720772FD0BC18L ^ l))] = (int)Nuker.b("c", (int)6586, (long)(0x3FFDA6CD163CDAF1L ^ l));
                            nArray5[Nuker.b("c", (int)29936, (long)(0x29123009CEAE37B2L ^ l))] = (int)Nuker.b("c", (int)4859, (long)(0x2E87DD8404B951B2L ^ l));
                            nArray5[Nuker.b("c", (int)17214, (long)(0x4F2A89F21989005EL ^ l))] = (int)Nuker.b("c", (int)1987, (long)(0x6E688182F17944B5L ^ l));
                            nArray5[Nuker.b("c", (int)475, (long)(0x721A0089FDA1C2ACL ^ l))] = (int)Nuker.b("c", (int)13071, (long)(0x28D62A6D545D7052L ^ l));
                            nArray5[Nuker.b("c", (int)23114, (long)(0x52A6D0B0B869192FL ^ l))] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            this.mode2 = new bZ((xr)this, N9.N((int[])nArray5));
                            int[] nArray6 = new int[Nuker.b("c", (int)29936, (long)(0x29123009CEAE37B2L ^ l))];
                            nArray6[0] = (int)Nuker.b("c", (int)29466, (long)(0x1AE30E09C3E306EL ^ l));
                            nArray6[1] = (int)Nuker.b("c", (int)12360, (long)(0x5DD22DBBE8C4733DL ^ l));
                            nArray6[2] = (int)Nuker.b("c", (int)12654, (long)(0x1D04208185CBF205L ^ l));
                            nArray6[3] = (int)Nuker.b("c", (int)13280, (long)(0x4242A462C08EF0A1L ^ l));
                            nArray6[4] = (int)Nuker.b("c", (int)6586, (long)(0x3FFDA6CD163CDAF1L ^ l));
                            nArray6[5] = (int)Nuker.b("c", (int)10614, (long)(0x2ADB38DD4E9DEA18L ^ l));
                            nArray6[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))] = (int)Nuker.b("c", (int)1987, (long)(0x6E688182F17944B5L ^ l));
                            nArray6[Nuker.b("c", (int)16047, (long)(0x268E3E9DBF95FDF8L ^ l))] = (int)Nuker.b("c", (int)25812, (long)(0x4F23D406718227AAL ^ l));
                            nArray6[Nuker.b("c", (int)32633, (long)(0x34E720772FD0BC18L ^ l))] = (int)Nuker.b("c", (int)21322, (long)(0x79A23D5B86779004L ^ l));
                            this.option4 = new ri(this.mode2, N9.N((int[])nArray6));
                            int[] nArray7 = new int[Nuker.b("c", (int)32633, (long)(0x34E720772FD0BC18L ^ l))];
                            nArray7[0] = (int)Nuker.b("c", (int)17803, (long)(0x1B3BC25C0D7E86C8L ^ l));
                            nArray7[1] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray7[2] = (int)Nuker.b("c", (int)4532, (long)(0x3959482CF88BD2EEL ^ l));
                            nArray7[3] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray7[4] = (int)Nuker.b("c", (int)16510, (long)(0x5B2AFFB105E7030FL ^ l));
                            nArray7[5] = (int)Nuker.b("c", (int)21322, (long)(0x79A23D5B86779004L ^ l));
                            nArray7[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray7[Nuker.b("c", (int)16047, (long)(0x268E3E9DBF95FDF8L ^ l))] = (int)Nuker.b("c", (int)10053, (long)(0x3EAF6495EA71641BL ^ l));
                            this.option5 = new ri(this.mode2, N9.N((int[])nArray7));
                            this.option6 = new ri(this.mode2, N9.N((int[])new int[]{(int)Nuker.b("c", (int)5373, (long)(0x7819D1D14665579EL ^ l)), (int)Nuker.b("c", (int)4532, (long)(0x3959482CF88BD2EEL ^ l)), (int)Nuker.b("c", (int)4532, (long)(0x3959482CF88BD2EEL ^ l))}));
                            int[] nArray8 = new int[Nuker.b("c", (int)17372, (long)(0x7C1D5F36422A0099L ^ l))];
                            nArray8[0] = (int)Nuker.b("c", (int)17803, (long)(0x1B3BC25C0D7E86C8L ^ l));
                            nArray8[1] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray8[2] = (int)Nuker.b("c", (int)4532, (long)(0x3959482CF88BD2EEL ^ l));
                            nArray8[3] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray8[4] = (int)Nuker.b("c", (int)16510, (long)(0x5B2AFFB105E7030FL ^ l));
                            nArray8[5] = (int)Nuker.b("c", (int)21322, (long)(0x79A23D5B86779004L ^ l));
                            nArray8[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))] = (int)Nuker.b("c", (int)1987, (long)(0x6E688182F17944B5L ^ l));
                            nArray8[Nuker.b("c", (int)16047, (long)(0x268E3E9DBF95FDF8L ^ l))] = (int)Nuker.b("c", (int)12654, (long)(0x1D04208185CBF205L ^ l));
                            nArray8[Nuker.b("c", (int)32633, (long)(0x34E720772FD0BC18L ^ l))] = (int)Nuker.b("c", (int)13071, (long)(0x28D62A6D545D7052L ^ l));
                            nArray8[Nuker.b("c", (int)29936, (long)(0x29123009CEAE37B2L ^ l))] = (int)Nuker.b("c", (int)6586, (long)(0x3FFDA6CD163CDAF1L ^ l));
                            nArray8[Nuker.b("c", (int)17214, (long)(0x4F2A89F21989005EL ^ l))] = (int)Nuker.b("c", (int)10695, (long)(0x583818B84220EA88L ^ l));
                            nArray8[Nuker.b("c", (int)475, (long)(0x721A0089FDA1C2ACL ^ l))] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray8[Nuker.b("c", (int)23114, (long)(0x52A6D0B0B869192FL ^ l))] = (int)Nuker.b("c", (int)8237, (long)(0x22976EE66342E361L ^ l));
                            this.keybind1 = new bE((xr)this, N9.N((int[])nArray8)).i(fS.NONE);
                            int[] nArray9 = new int[Nuker.b("c", (int)23114, (long)(0x52A6D0B0B869192FL ^ l))];
                            nArray9[0] = (int)Nuker.b("c", (int)4859, (long)(0x2E87DD8404B951B2L ^ l));
                            nArray9[1] = (int)Nuker.b("c", (int)1987, (long)(0x6E688182F17944B5L ^ l));
                            nArray9[2] = (int)Nuker.b("c", (int)13071, (long)(0x28D62A6D545D7052L ^ l));
                            nArray9[3] = (int)Nuker.b("c", (int)1987, (long)(0x6E688182F17944B5L ^ l));
                            nArray9[4] = (int)Nuker.b("c", (int)13071, (long)(0x28D62A6D545D7052L ^ l));
                            nArray9[5] = (int)Nuker.b("c", (int)17611, (long)(0x741A0D46F20B07B4L ^ l));
                            nArray9[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))] = (int)Nuker.b("c", (int)6586, (long)(0x3FFDA6CD163CDAF1L ^ l));
                            nArray9[Nuker.b("c", (int)16047, (long)(0x268E3E9DBF95FDF8L ^ l))] = (int)Nuker.b("c", (int)17803, (long)(0x1B3BC25C0D7E86C8L ^ l));
                            nArray9[Nuker.b("c", (int)32633, (long)(0x34E720772FD0BC18L ^ l))] = (int)Nuker.b("c", (int)4295, (long)(0x103647A3858538AL ^ l));
                            nArray9[Nuker.b("c", (int)29936, (long)(0x29123009CEAE37B2L ^ l))] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray9[Nuker.b("c", (int)17214, (long)(0x4F2A89F21989005EL ^ l))] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray9[Nuker.b("c", (int)475, (long)(0x721A0089FDA1C2ACL ^ l))] = (int)Nuker.b("c", (int)10053, (long)(0x3EAF6495EA71641BL ^ l));
                            this.mode3 = new bZ((xr)this, N9.N((int[])nArray9));
                            int[] nArray10 = new int[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))];
                            nArray10[0] = (int)Nuker.b("c", (int)24371, (long)(0x40F4688FB96B9C67L ^ l));
                            nArray10[1] = (int)Nuker.b("c", (int)12654, (long)(0x1D04208185CBF205L ^ l));
                            nArray10[2] = (int)Nuker.b("c", (int)12360, (long)(0x5DD22DBBE8C4733DL ^ l));
                            nArray10[3] = (int)Nuker.b("c", (int)13280, (long)(0x4242A462C08EF0A1L ^ l));
                            nArray10[4] = (int)Nuker.b("c", (int)5766, (long)(0x3088B8B5BB97D5D6L ^ l));
                            nArray10[5] = (int)Nuker.b("c", (int)4532, (long)(0x3959482CF88BD2EEL ^ l));
                            this.option7 = new ri(this.mode3, N9.N((int[])nArray10));
                            int[] nArray11 = new int[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))];
                            nArray11[0] = (int)Nuker.b("c", (int)29466, (long)(0x1AE30E09C3E306EL ^ l));
                            nArray11[1] = (int)Nuker.b("c", (int)5766, (long)(0x3088B8B5BB97D5D6L ^ l));
                            nArray11[2] = (int)Nuker.b("c", (int)25812, (long)(0x4F23D406718227AAL ^ l));
                            nArray11[3] = (int)Nuker.b("c", (int)21322, (long)(0x79A23D5B86779004L ^ l));
                            nArray11[4] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray11[5] = (int)Nuker.b("c", (int)12360, (long)(0x5DD22DBBE8C4733DL ^ l));
                            this.option8 = new ri(this.mode3, N9.N((int[])nArray11));
                            int[] nArray12 = new int[Nuker.b("c", (int)16047, (long)(0x268E3E9DBF95FDF8L ^ l))];
                            nArray12[0] = (int)Nuker.b("c", (int)29466, (long)(0x1AE30E09C3E306EL ^ l));
                            nArray12[1] = (int)Nuker.b("c", (int)5766, (long)(0x3088B8B5BB97D5D6L ^ l));
                            nArray12[2] = (int)Nuker.b("c", (int)25812, (long)(0x4F23D406718227AAL ^ l));
                            nArray12[3] = (int)Nuker.b("c", (int)21322, (long)(0x79A23D5B86779004L ^ l));
                            nArray12[4] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray12[5] = (int)Nuker.b("c", (int)25812, (long)(0x4F23D406718227AAL ^ l));
                            nArray12[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))] = (int)Nuker.b("c", (int)21322, (long)(0x79A23D5B86779004L ^ l));
                            this.option9 = new ri(this.mode3, N9.N((int[])nArray12));
                            this.component1 = new AV((xr)this);
                            int[] nArray13 = new int[Nuker.b("c", (int)29936, (long)(0x29123009CEAE37B2L ^ l))];
                            nArray13[0] = (int)Nuker.b("c", (int)10614, (long)(0x2ADB38DD4E9DEA18L ^ l));
                            nArray13[1] = (int)Nuker.b("c", (int)1987, (long)(0x6E688182F17944B5L ^ l));
                            nArray13[2] = (int)Nuker.b("c", (int)13280, (long)(0x4242A462C08EF0A1L ^ l));
                            nArray13[3] = (int)Nuker.b("c", (int)1987, (long)(0x6E688182F17944B5L ^ l));
                            nArray13[4] = (int)Nuker.b("c", (int)21322, (long)(0x79A23D5B86779004L ^ l));
                            nArray13[5] = (int)Nuker.b("c", (int)6586, (long)(0x3FFDA6CD163CDAF1L ^ l));
                            nArray13[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))] = (int)Nuker.b("c", (int)29466, (long)(0x1AE30E09C3E306EL ^ l));
                            nArray13[Nuker.b("c", (int)16047, (long)(0x268E3E9DBF95FDF8L ^ l))] = (int)Nuker.b("c", (int)32101, (long)(0x6043DADE5FFA3E17L ^ l));
                            nArray13[Nuker.b("c", (int)32633, (long)(0x34E720772FD0BC18L ^ l))] = (int)Nuker.b("c", (int)624, (long)(0x1B8D5CA368ACC128L ^ l));
                            this.component2 = new A5((xr)this, N9.N((int[])nArray13));
                            int[] nArray14 = new int[Nuker.b("c", (int)16047, (long)(0x268E3E9DBF95FDF8L ^ l))];
                            nArray14[0] = (int)Nuker.b("c", (int)32101, (long)(0x6043DADE5FFA3E17L ^ l));
                            nArray14[1] = (int)Nuker.b("c", (int)4295, (long)(0x103647A3858538AL ^ l));
                            nArray14[2] = (int)Nuker.b("c", (int)21322, (long)(0x79A23D5B86779004L ^ l));
                            nArray14[3] = (int)Nuker.b("c", (int)1987, (long)(0x6E688182F17944B5L ^ l));
                            nArray14[4] = (int)Nuker.b("c", (int)12654, (long)(0x1D04208185CBF205L ^ l));
                            nArray14[5] = (int)Nuker.b("c", (int)13071, (long)(0x28D62A6D545D7052L ^ l));
                            nArray14[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))] = (int)Nuker.b("c", (int)25812, (long)(0x4F23D406718227AAL ^ l));
                            this.group1 = new bu((xr)this, N9.N((int[])nArray14));
                            int[] nArray15 = new int[Nuker.b("c", (int)23114, (long)(0x52A6D0B0B869192FL ^ l))];
                            nArray15[0] = (int)Nuker.b("c", (int)682, (long)(0x3B75672E303441CCL ^ l));
                            nArray15[1] = (int)Nuker.b("c", (int)17611, (long)(0x741A0D46F20B07B4L ^ l));
                            nArray15[2] = (int)Nuker.b("c", (int)13071, (long)(0x28D62A6D545D7052L ^ l));
                            nArray15[3] = (int)Nuker.b("c", (int)12654, (long)(0x1D04208185CBF205L ^ l));
                            nArray15[4] = (int)Nuker.b("c", (int)12360, (long)(0x5DD22DBBE8C4733DL ^ l));
                            nArray15[5] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray15[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))] = (int)Nuker.b("c", (int)6586, (long)(0x3FFDA6CD163CDAF1L ^ l));
                            nArray15[Nuker.b("c", (int)16047, (long)(0x268E3E9DBF95FDF8L ^ l))] = (int)Nuker.b("c", (int)17042, (long)(0xC1E1D739B5D81FFL ^ l));
                            nArray15[Nuker.b("c", (int)32633, (long)(0x34E720772FD0BC18L ^ l))] = (int)Nuker.b("c", (int)5766, (long)(0x3088B8B5BB97D5D6L ^ l));
                            nArray15[Nuker.b("c", (int)29936, (long)(0x29123009CEAE37B2L ^ l))] = (int)Nuker.b("c", (int)4532, (long)(0x3959482CF88BD2EEL ^ l));
                            nArray15[Nuker.b("c", (int)17214, (long)(0x4F2A89F21989005EL ^ l))] = (int)Nuker.b("c", (int)4532, (long)(0x3959482CF88BD2EEL ^ l));
                            nArray15[Nuker.b("c", (int)475, (long)(0x721A0089FDA1C2ACL ^ l))] = (int)Nuker.b("c", (int)25812, (long)(0x4F23D406718227AAL ^ l));
                            this.groupOption1 = new rR(this.group1, N9.N((int[])nArray15));
                            int[] nArray16 = new int[Nuker.b("c", (int)29936, (long)(0x29123009CEAE37B2L ^ l))];
                            nArray16[0] = (int)Nuker.b("c", (int)4859, (long)(0x2E87DD8404B951B2L ^ l));
                            nArray16[1] = (int)Nuker.b("c", (int)1987, (long)(0x6E688182F17944B5L ^ l));
                            nArray16[2] = (int)Nuker.b("c", (int)13071, (long)(0x28D62A6D545D7052L ^ l));
                            nArray16[3] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray16[4] = (int)Nuker.b("c", (int)6586, (long)(0x3FFDA6CD163CDAF1L ^ l));
                            nArray16[5] = (int)Nuker.b("c", (int)29466, (long)(0x1AE30E09C3E306EL ^ l));
                            nArray16[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))] = (int)Nuker.b("c", (int)4532, (long)(0x3959482CF88BD2EEL ^ l));
                            nArray16[Nuker.b("c", (int)16047, (long)(0x268E3E9DBF95FDF8L ^ l))] = (int)Nuker.b("c", (int)5766, (long)(0x3088B8B5BB97D5D6L ^ l));
                            nArray16[Nuker.b("c", (int)32633, (long)(0x34E720772FD0BC18L ^ l))] = (int)Nuker.b("c", (int)21322, (long)(0x79A23D5B86779004L ^ l));
                            this.groupOption2 = new rR(this.group1, N9.N((int[])nArray16));
                            int[] nArray17 = new int[Nuker.b("c", (int)475, (long)(0x721A0089FDA1C2ACL ^ l))];
                            nArray17[0] = (int)Nuker.b("c", (int)17803, (long)(0x1B3BC25C0D7E86C8L ^ l));
                            nArray17[1] = (int)Nuker.b("c", (int)5766, (long)(0x3088B8B5BB97D5D6L ^ l));
                            nArray17[2] = (int)Nuker.b("c", (int)23927, (long)(0x77AE7CD424591E0BL ^ l));
                            nArray17[3] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray17[4] = (int)Nuker.b("c", (int)6586, (long)(0x3FFDA6CD163CDAF1L ^ l));
                            nArray17[5] = (int)Nuker.b("c", (int)17171, (long)(0x41B8E7ED244D807AL ^ l));
                            nArray17[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))] = (int)Nuker.b("c", (int)12360, (long)(0x5DD22DBBE8C4733DL ^ l));
                            nArray17[Nuker.b("c", (int)16047, (long)(0x268E3E9DBF95FDF8L ^ l))] = (int)Nuker.b("c", (int)12654, (long)(0x1D04208185CBF205L ^ l));
                            nArray17[Nuker.b("c", (int)32633, (long)(0x34E720772FD0BC18L ^ l))] = (int)Nuker.b("c", (int)10953, (long)(0x789D63939702E9ABL ^ l));
                            nArray17[Nuker.b("c", (int)29936, (long)(0x29123009CEAE37B2L ^ l))] = (int)Nuker.b("c", (int)13071, (long)(0x28D62A6D545D7052L ^ l));
                            nArray17[Nuker.b("c", (int)17214, (long)(0x4F2A89F21989005EL ^ l))] = (int)Nuker.b("c", (int)10053, (long)(0x3EAF6495EA71641BL ^ l));
                            this.groupOption3 = new rR(this.group1, N9.N((int[])nArray17));
                            int[] nArray18 = new int[Nuker.b("c", (int)17372, (long)(0x7C1D5F36422A0099L ^ l))];
                            nArray18[0] = (int)Nuker.b("c", (int)6322, (long)(0x3D908CE30AB2DBCAL ^ l));
                            nArray18[1] = (int)Nuker.b("c", (int)5942, (long)(0x11607CF034865451L ^ l));
                            nArray18[2] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray18[3] = (int)Nuker.b("c", (int)16510, (long)(0x5B2AFFB105E7030FL ^ l));
                            nArray18[4] = (int)Nuker.b("c", (int)23488, (long)(0x553040AE904F98A8L ^ l));
                            nArray18[5] = (int)Nuker.b("c", (int)6586, (long)(0x3FFDA6CD163CDAF1L ^ l));
                            nArray18[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))] = (int)Nuker.b("c", (int)3016, (long)(0xCFCC041CC0488FL ^ l));
                            nArray18[Nuker.b("c", (int)16047, (long)(0x268E3E9DBF95FDF8L ^ l))] = (int)Nuker.b("c", (int)5766, (long)(0x3088B8B5BB97D5D6L ^ l));
                            nArray18[Nuker.b("c", (int)32633, (long)(0x34E720772FD0BC18L ^ l))] = (int)Nuker.b("c", (int)8237, (long)(0x22976EE66342E361L ^ l));
                            nArray18[Nuker.b("c", (int)29936, (long)(0x29123009CEAE37B2L ^ l))] = (int)Nuker.b("c", (int)16510, (long)(0x5B2AFFB105E7030FL ^ l));
                            nArray18[Nuker.b("c", (int)17214, (long)(0x4F2A89F21989005EL ^ l))] = (int)Nuker.b("c", (int)5766, (long)(0x3088B8B5BB97D5D6L ^ l));
                            nArray18[Nuker.b("c", (int)475, (long)(0x721A0089FDA1C2ACL ^ l))] = (int)Nuker.b("c", (int)25812, (long)(0x4F23D406718227AAL ^ l));
                            nArray18[Nuker.b("c", (int)23114, (long)(0x52A6D0B0B869192FL ^ l))] = (int)Nuker.b("c", (int)21322, (long)(0x79A23D5B86779004L ^ l));
                            this.groupOption4 = new rR(this.group1, N9.N((int[])nArray18)).O();
                            int[] nArray19 = new int[Nuker.b("c", (int)23114, (long)(0x52A6D0B0B869192FL ^ l))];
                            nArray19[0] = (int)Nuker.b("c", (int)5373, (long)(0x7819D1D14665579EL ^ l));
                            nArray19[1] = (int)Nuker.b("c", (int)27280, (long)(0x3C8FBCE1B7BC29E0L ^ l));
                            nArray19[2] = (int)Nuker.b("c", (int)12654, (long)(0x1D04208185CBF205L ^ l));
                            nArray19[3] = (int)Nuker.b("c", (int)1987, (long)(0x6E688182F17944B5L ^ l));
                            nArray19[4] = (int)Nuker.b("c", (int)10053, (long)(0x3EAF6495EA71641BL ^ l));
                            nArray19[5] = (int)Nuker.b("c", (int)6586, (long)(0x3FFDA6CD163CDAF1L ^ l));
                            nArray19[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))] = (int)Nuker.b("c", (int)29466, (long)(0x1AE30E09C3E306EL ^ l));
                            nArray19[Nuker.b("c", (int)16047, (long)(0x268E3E9DBF95FDF8L ^ l))] = (int)Nuker.b("c", (int)4532, (long)(0x3959482CF88BD2EEL ^ l));
                            nArray19[Nuker.b("c", (int)32633, (long)(0x34E720772FD0BC18L ^ l))] = (int)Nuker.b("c", (int)10953, (long)(0x789D63939702E9ABL ^ l));
                            nArray19[Nuker.b("c", (int)29936, (long)(0x29123009CEAE37B2L ^ l))] = (int)Nuker.b("c", (int)1987, (long)(0x6E688182F17944B5L ^ l));
                            nArray19[Nuker.b("c", (int)17214, (long)(0x4F2A89F21989005EL ^ l))] = (int)Nuker.b("c", (int)10053, (long)(0x3EAF6495EA71641BL ^ l));
                            nArray19[Nuker.b("c", (int)475, (long)(0x721A0089FDA1C2ACL ^ l))] = (int)Nuker.b("c", (int)25812, (long)(0x4F23D406718227AAL ^ l));
                            this.group2 = new bu((xr)this, N9.N((int[])nArray19));
                            this.groupOption5 = new rR(this.group2, N9.N((int[])new int[]{(int)Nuker.b("c", (int)17042, (long)(0xC1E1D739B5D81FFL ^ l)), (int)Nuker.b("c", (int)5766, (long)(0x3088B8B5BB97D5D6L ^ l)), (int)Nuker.b("c", (int)21322, (long)(0x79A23D5B86779004L ^ l)), (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l)), (int)Nuker.b("c", (int)12360, (long)(0x5DD22DBBE8C4733DL ^ l))}));
                            this.groupOption6 = new rR(this.group2, N9.N((int[])new int[]{(int)Nuker.b("c", (int)10614, (long)(0x2ADB38DD4E9DEA18L ^ l)), (int)Nuker.b("c", (int)5766, (long)(0x3088B8B5BB97D5D6L ^ l)), (int)Nuker.b("c", (int)27280, (long)(0x3C8FBCE1B7BC29E0L ^ l)), (int)Nuker.b("c", (int)5766, (long)(0x3088B8B5BB97D5D6L ^ l))}));
                            int[] nArray20 = new int[Nuker.b("c", (int)23114, (long)(0x52A6D0B0B869192FL ^ l))];
                            nArray20[0] = (int)Nuker.b("c", (int)3016, (long)(0xCFCC041CC0488FL ^ l));
                            nArray20[1] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray20[2] = (int)Nuker.b("c", (int)13071, (long)(0x28D62A6D545D7052L ^ l));
                            nArray20[3] = (int)Nuker.b("c", (int)10053, (long)(0x3EAF6495EA71641BL ^ l));
                            nArray20[4] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray20[5] = (int)Nuker.b("c", (int)12360, (long)(0x5DD22DBBE8C4733DL ^ l));
                            nArray20[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))] = (int)Nuker.b("c", (int)6586, (long)(0x3FFDA6CD163CDAF1L ^ l));
                            nArray20[Nuker.b("c", (int)16047, (long)(0x268E3E9DBF95FDF8L ^ l))] = (int)Nuker.b("c", (int)19609, (long)(0x4DB05BA06F930FF5L ^ l));
                            nArray20[Nuker.b("c", (int)32633, (long)(0x34E720772FD0BC18L ^ l))] = (int)Nuker.b("c", (int)4532, (long)(0x3959482CF88BD2EEL ^ l));
                            nArray20[Nuker.b("c", (int)29936, (long)(0x29123009CEAE37B2L ^ l))] = (int)Nuker.b("c", (int)12654, (long)(0x1D04208185CBF205L ^ l));
                            nArray20[Nuker.b("c", (int)17214, (long)(0x4F2A89F21989005EL ^ l))] = (int)Nuker.b("c", (int)16510, (long)(0x5B2AFFB105E7030FL ^ l));
                            nArray20[Nuker.b("c", (int)475, (long)(0x721A0089FDA1C2ACL ^ l))] = (int)Nuker.b("c", (int)23488, (long)(0x553040AE904F98A8L ^ l));
                            this.toggle1 = (AQ)new AQ((xr)this, N9.N((int[])nArray20)).A((Object)false);
                            int[] nArray21 = new int[Nuker.b("c", (int)17372, (long)(0x7C1D5F36422A0099L ^ l))];
                            nArray21[0] = (int)Nuker.b("c", (int)32101, (long)(0x6043DADE5FFA3E17L ^ l));
                            nArray21[1] = (int)Nuker.b("c", (int)10953, (long)(0x789D63939702E9ABL ^ l));
                            nArray21[2] = (int)Nuker.b("c", (int)21322, (long)(0x79A23D5B86779004L ^ l));
                            nArray21[3] = (int)Nuker.b("c", (int)4532, (long)(0x3959482CF88BD2EEL ^ l));
                            nArray21[4] = (int)Nuker.b("c", (int)1987, (long)(0x6E688182F17944B5L ^ l));
                            nArray21[5] = (int)Nuker.b("c", (int)13071, (long)(0x28D62A6D545D7052L ^ l));
                            nArray21[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray21[Nuker.b("c", (int)16047, (long)(0x268E3E9DBF95FDF8L ^ l))] = (int)Nuker.b("c", (int)6586, (long)(0x3FFDA6CD163CDAF1L ^ l));
                            nArray21[Nuker.b("c", (int)32633, (long)(0x34E720772FD0BC18L ^ l))] = (int)Nuker.b("c", (int)6322, (long)(0x3D908CE30AB2DBCAL ^ l));
                            nArray21[Nuker.b("c", (int)29936, (long)(0x29123009CEAE37B2L ^ l))] = (int)Nuker.b("c", (int)12654, (long)(0x1D04208185CBF205L ^ l));
                            nArray21[Nuker.b("c", (int)17214, (long)(0x4F2A89F21989005EL ^ l))] = (int)Nuker.b("c", (int)4532, (long)(0x3959482CF88BD2EEL ^ l));
                            nArray21[Nuker.b("c", (int)475, (long)(0x721A0089FDA1C2ACL ^ l))] = (int)Nuker.b("c", (int)12654, (long)(0x1D04208185CBF205L ^ l));
                            nArray21[Nuker.b("c", (int)23114, (long)(0x52A6D0B0B869192FL ^ l))] = (int)Nuker.b("c", (int)12360, (long)(0x5DD22DBBE8C4733DL ^ l));
                            this.color1 = new AG((xr)this, N9.N((int[])nArray21)).Y(_P.y().e().z()).m(false);
                            int[] nArray22 = new int[Nuker.b("c", (int)17214, (long)(0x4F2A89F21989005EL ^ l))];
                            nArray22[0] = (int)Nuker.b("c", (int)29466, (long)(0x1AE30E09C3E306EL ^ l));
                            nArray22[1] = (int)Nuker.b("c", (int)1987, (long)(0x6E688182F17944B5L ^ l));
                            nArray22[2] = (int)Nuker.b("c", (int)4532, (long)(0x3959482CF88BD2EEL ^ l));
                            nArray22[3] = (int)Nuker.b("c", (int)4532, (long)(0x3959482CF88BD2EEL ^ l));
                            nArray22[4] = (int)Nuker.b("c", (int)6586, (long)(0x3FFDA6CD163CDAF1L ^ l));
                            nArray22[5] = (int)Nuker.b("c", (int)6322, (long)(0x3D908CE30AB2DBCAL ^ l));
                            nArray22[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))] = (int)Nuker.b("c", (int)12654, (long)(0x1D04208185CBF205L ^ l));
                            nArray22[Nuker.b("c", (int)16047, (long)(0x268E3E9DBF95FDF8L ^ l))] = (int)Nuker.b("c", (int)4532, (long)(0x3959482CF88BD2EEL ^ l));
                            nArray22[Nuker.b("c", (int)32633, (long)(0x34E720772FD0BC18L ^ l))] = (int)Nuker.b("c", (int)12654, (long)(0x1D04208185CBF205L ^ l));
                            nArray22[Nuker.b("c", (int)29936, (long)(0x29123009CEAE37B2L ^ l))] = (int)Nuker.b("c", (int)12360, (long)(0x5DD22DBBE8C4733DL ^ l));
                            this.color2 = new AG((xr)this, N9.N((int[])nArray22)).Y(_P.y().e().z().c(0.5)).m(false);
                            int[] nArray23 = new int[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))];
                            nArray23[0] = (int)Nuker.b("c", (int)29466, (long)(0x1AE30E09C3E306EL ^ l));
                            nArray23[1] = (int)Nuker.b("c", (int)1987, (long)(0x6E688182F17944B5L ^ l));
                            nArray23[2] = (int)Nuker.b("c", (int)4532, (long)(0x3959482CF88BD2EEL ^ l));
                            nArray23[3] = (int)Nuker.b("c", (int)4532, (long)(0x3959482CF88BD2EEL ^ l));
                            nArray23[4] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray23[5] = (int)Nuker.b("c", (int)10053, (long)(0x3EAF6495EA71641BL ^ l));
                            this.toggle2 = (AQ)new AQ((xr)this, N9.N((int[])nArray23)).A((Object)false);
                            int[] nArray24 = new int[Nuker.b("c", (int)16645, (long)(0x2B4D143F1F170241L ^ l))];
                            nArray24[0] = (int)Nuker.b("c", (int)4859, (long)(0x2E87DD8404B951B2L ^ l));
                            nArray24[1] = (int)Nuker.b("c", (int)1987, (long)(0x6E688182F17944B5L ^ l));
                            nArray24[2] = (int)Nuker.b("c", (int)13071, (long)(0x28D62A6D545D7052L ^ l));
                            nArray24[3] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray24[4] = (int)Nuker.b("c", (int)6586, (long)(0x3FFDA6CD163CDAF1L ^ l));
                            nArray24[5] = (int)Nuker.b("c", (int)682, (long)(0x3B75672E303441CCL ^ l));
                            nArray24[Nuker.b("c", (int)10569, (long)(0x65E576D4C1626A12L ^ l))] = (int)Nuker.b("c", (int)13071, (long)(0x28D62A6D545D7052L ^ l));
                            nArray24[Nuker.b("c", (int)16047, (long)(0x268E3E9DBF95FDF8L ^ l))] = (int)Nuker.b("c", (int)6586, (long)(0x3FFDA6CD163CDAF1L ^ l));
                            nArray24[Nuker.b("c", (int)32633, (long)(0x34E720772FD0BC18L ^ l))] = (int)Nuker.b("c", (int)17803, (long)(0x1B3BC25C0D7E86C8L ^ l));
                            nArray24[Nuker.b("c", (int)29936, (long)(0x29123009CEAE37B2L ^ l))] = (int)Nuker.b("c", (int)16510, (long)(0x5B2AFFB105E7030FL ^ l));
                            nArray24[Nuker.b("c", (int)17214, (long)(0x4F2A89F21989005EL ^ l))] = (int)Nuker.b("c", (int)12360, (long)(0x5DD22DBBE8C4733DL ^ l));
                            nArray24[Nuker.b("c", (int)475, (long)(0x721A0089FDA1C2ACL ^ l))] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray24[Nuker.b("c", (int)23114, (long)(0x52A6D0B0B869192FL ^ l))] = (int)Nuker.b("c", (int)17441, (long)(0x35E13FCCDD30876BL ^ l));
                            nArray24[Nuker.b("c", (int)17372, (long)(0x7C1D5F36422A0099L ^ l))] = (int)Nuker.b("c", (int)13071, (long)(0x28D62A6D545D7052L ^ l));
                            nArray24[Nuker.b("c", (int)15360, (long)(0x21EE9FACDF8D7F55L ^ l))] = (int)Nuker.b("c", (int)25812, (long)(0x4F23D406718227AAL ^ l));
                            this.toggle3 = (AQ)new AQ((xr)this, N9.N((int[])nArray24)).A((Object)false);
                            this.timer1 = aZ.I();
                            this.slider1.P(() -> {
                                boolean bl;
                                block2: {
                                    block3: {
                                        l2 = ab ^ l2;
                                        CallSite callSite = Nuker.c("\u00c9", (long)564345629681684597L, (long)l2);
                                        try {
                                            bl = this.option3.P();
                                            if (callSite == false) break block2;
                                            if (bl) break block3;
                                        }
                                        catch (Pl pl) {
                                            throw Nuker.c("\u00c9", (Object)((Object)pl), (long)564188879877688970L, (long)l2);
                                        }
                                        bl = true;
                                        break block2;
                                    }
                                    bl = false;
                                }
                                return bl;
                            });
                            this.slider2.P(() -> ((ri)this.option3).P());
                            this.slider3.P(() -> ((ri)this.option3).P());
                            this.slider4.P(() -> ((ri)this.option3).P());
                            this.slider5.P(() -> ((ri)this.option3).P());
                            this.slider6.P(() -> ((ri)this.option3).P());
                            this.slider7.P(() -> ((ri)this.option3).P());
                            this.keybind1.P(() -> ((ri)this.option5).P());
                            this.color1.P(() -> ((AQ)this.toggle1).f());
                            this.color2.P(() -> ((AQ)this.toggle1).f());
                            this.toggle2.P(() -> ((AQ)this.toggle1).f());
                            if (Nuker.c("\u00c9", (long)-1052299026092480719L, (long)l) != false) break block4;
                            if (callSite == false) break block5;
                        }
                        catch (Pl pl) {
                            throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-1052369354900031429L, (long)l);
                        }
                        bl = false;
                        break block6;
                    }
                    catch (Pl pl) {
                        throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-1052369354900031429L, (long)l);
                    }
                }
                bl = true;
            }
            Nuker.c("\u00c9", (boolean)bl, (long)-1052198050105370976L, (long)l);
        }
    }

    public void W() {
        super.W();
        _P.l().x(this);
        this.state1 = null;
        this.state2 = null;
    }

    @EventHandler
    public void S(Y4 event) {
        block25: {
            block24: {
                Nuker u42;
                CallSite callSite;
                long l;
                long l2;
                block22: {
                    block23: {
                        block20: {
                            block21: {
                                Object object;
                                block18: {
                                    block19: {
                                        l2 = ab ^ 0x522C619E617DL;
                                        l = l2 ^ 0x6588FED3A96CL;
                                        callSite = Nuker.c("\u00c9", (long)2228404266230198009L, (long)l2);
                                        try {
                                            try {
                                                object = this;
                                                if (callSite != false) break block18;
                                                if (object.k()) break block19;
                                            }
                                            catch (Pl pl) {
                                                throw Nuker.c("\u00c9", (Object)((Object)pl), (long)2229083514915313585L, (long)l2);
                                            }
                                            return;
                                        }
                                        catch (Pl pl) {
                                            throw Nuker.c("\u00c9", (Object)((Object)pl), (long)2229083514915313585L, (long)l2);
                                        }
                                    }
                                    try {
                                        u42 = this;
                                        if (callSite != false) break block20;
                                        object = u42.b.f();
                                    }
                                    catch (Pl pl) {
                                        throw Nuker.c("\u00c9", (Object)((Object)pl), (long)2229083514915313585L, (long)l2);
                                    }
                                }
                                try {
                                    try {
                                        if (((Boolean)object).booleanValue() || ia.N().g().P() == CT.W) break block21;
                                    }
                                    catch (Pl pl) {
                                        throw Nuker.c("\u00c9", (Object)((Object)pl), (long)2229083514915313585L, (long)l2);
                                    }
                                    return;
                                }
                                catch (Pl pl) {
                                    throw Nuker.c("\u00c9", (Object)((Object)pl), (long)2229083514915313585L, (long)l2);
                                }
                            }
                            u42 = this;
                        }
                        try {
                            try {
                                if (callSite != false) break block22;
                                if (u42.q != null) break block23;
                            }
                            catch (Pl pl) {
                                throw Nuker.c("\u00c9", (Object)((Object)pl), (long)2229083514915313585L, (long)l2);
                            }
                            return;
                        }
                        catch (Pl pl) {
                            throw Nuker.c("\u00c9", (Object)((Object)pl), (long)2229083514915313585L, (long)l2);
                        }
                    }
                    u42 = this;
                }
                try {
                    try {
                        if (callSite != false) break block24;
                        Object[] objectArray = new Object[1];
                        objectArray[0] = l;
                        if (u42.Q(objectArray)) break block25;
                    }
                    catch (Pl pl) {
                        throw Nuker.c("\u00c9", (Object)((Object)pl), (long)2229083514915313585L, (long)l2);
                    }
                    u42 = this;
                }
                catch (Pl pl) {
                    throw Nuker.c("\u00c9", (Object)((Object)pl), (long)2229083514915313585L, (long)l2);
                }
            }
            u42.q = null;
            return;
        }
        ER eR = _P.n();
        eR.S((Object)this, this.state2.U(), this.component1.Q(), Priority.NORMAL);
    }

    @EventHandler
    public void C(Y5 event) {
        block61: {
            block60: {
                block58: {
                    v0 = local2_2 = Nuker.ab ^ 38436611043250L;
                    local4_3 = v0 ^ 112368113401919L;
                    local6_4 = v0 ^ 65262201915169L;
                    local8_5 = v0 ^ 112426262094029L;
                    local10_6 = v0 ^ 114489363209222L;
                    local12_7 = v0 ^ 95471612782613L;
                    local14_8 = v0 ^ 33642151150208L;
                    local16_9 = Nuker.c("\u00c9", (long)5773800457760393089L, (long)local2_2);
                    try {
                        try {
                            v1    = this;
                            if (local16_9 == false) break block58;
                            if (!v1   .k()) {
                                return;
                            }
                        }
                        catch (Pl v2) {
                            throw Nuker.c("\u00c9", (Object)v2, (long)5773680129543149950L, (long)local2_2);
                        }
                    }
                    catch (Pl v3) {
                        throw Nuker.c("\u00c9", (Object)v3, (long)5773680129543149950L, (long)local2_2);
                    }
                    v1    = this.toggle3.f();
                }
                v4 = local20_10 = ((Boolean)v1   ).booleanValue();
                try {
                    if (local16_9 == false) break block60;
                    if (v4 == 0) {
                    }

                }
                catch (Pl v5) {
                    throw Nuker.c("\u00c9", (Object)v5, (long)5773680129543149950L, (long)local2_2);
                }
                local21_11 = local20_10 ^ Nuker.b("c", (int)21526, (long)(2005511274396005888L ^ local2_2));
                try {
                    if (local16_9 != false) {}

                    

                    v4 = local20_10 ^ Nuker.b("c", (int)12774, (long)(4959935892149195724L ^ local2_2));
                }
                catch (Pl v6) {
                    throw Nuker.c("\u00c9", (Object)v6, (long)5773680129543149950L, (long)local2_2);
                }
            }
            local21_11 = v4;
            try {
                try {
                    if (local16_9 == false) 

                    {
                        while (true) {
                            if (ia.N().g().P() != CT.W) {
                                return;
                            }
                            break block61;
                            break;
                        }
                    }

                }
                catch (Pl v7) {
                    throw Nuker.c("\u00c9", (Object)v7, (long)5773680129543149950L, (long)local2_2);
                }
            }
            catch (Pl v8) {
                throw Nuker.c("\u00c9", (Object)v8, (long)5773680129543149950L, (long)local2_2);
            }
        }
        block45: while (true) {
            block66: {
                block69: {
                    block64: {
                        block65: {
                            block63: {
                                block62: {
                                    try {
                                        try {
                                            v9 = this;
                                            if (local16_9 == false) break block62;
                                            if (v9.q != null) break block63;
                                        }
                                        catch (Pl v10) {
                                            throw Nuker.c("\u00c9", (Object)v10, (long)5773680129543149950L, (long)local2_2);
                                        }
                                        v9 = this;
                                    }
                                    catch (Pl v11) {
                                        throw Nuker.c("\u00c9", (Object)v11, (long)5773680129543149950L, (long)local2_2);
                                    }
                                }
                                v12 = new Object[1];
                                v12[0] = local10_6;
                                v9.q = this.T(v12);
                                return;
                            }
                            try {
                                try {
                                    v13 = _P.l().H((Object)this);
                                    if (local16_9 == false) break block64;
                                    if (v13 != 0) break block65;
                                }
                                catch (Pl v14) {
                                    throw Nuker.c("\u00c9", (Object)v14, (long)5773680129543149950L, (long)local2_2);
                                }
                                v15 = new Object[1];
                                v15[0] = local6_4;
                                this.groupOption3(v15);
                            }
                            catch (Pl v16) {
                                throw Nuker.c("\u00c9", (Object)v16, (long)5773680129543149950L, (long)local2_2);
                            }
                        }
                        v17 = this.option7.P();
                        if (local16_9 == false) break block69;
                        v13 = v17;
                        local20_10 = v17;
                    }
                    if (v13 == 0) {}
                    local21_11 = local20_10 ^ Nuker.b("c", (int)30920, (long)(645140698003184351L ^ local2_2));
                    try {
                        if (local16_9 != false) {}

                        

                        v17 = local20_10 ^ Nuker.b("c", (int)15301, (long)(3079605972392335869L ^ local2_2));
                    }
                    catch (Pl v18) {
                        throw Nuker.c("\u00c9", (Object)v18, (long)5773680129543149950L, (long)local2_2);
                    }
                }
                local21_11 = v17;
                try {
                    try {
                        if (local16_9 == false) 

                        {
                            while (true) {
                                v19 = new Object[1];
                                v19[0] = local14_8;
                                this.x(v19);
                                if (local16_9 != false) return;
                                break block66;
                                break;
                            }
                        }

                    }
                    catch (Pl v20) {
                        throw Nuker.c("\u00c9", (Object)v20, (long)5773680129543149950L, (long)local2_2);
                    }
                }
                catch (Pl v21) {
                    throw Nuker.c("\u00c9", (Object)v21, (long)5773680129543149950L, (long)local2_2);
                }
            }
            block47: while (true) {
                block67: {
                    block70: {
                        v22 = this.option9.P();
                        v23    = v22;
                        v24 = v22;
                        if (local16_9 == false) break block70;
                        local20_10 = v23   ;
                        if (v24 == 0) {}
                        local21_11 = local20_10 ^ Nuker.b("c", (int)19206, (long)(3990974878760904991L ^ local2_2));
                        try {
                            if (local16_9 != false) break block67;

                            

                            v24 = local20_10;
                            v23    = (int)Nuker.b("c", (int)23042, (long)(6535056041043605549L ^ local2_2));
                        }
                        catch (Pl v25) {
                            throw Nuker.c("\u00c9", (Object)v25, (long)5773680129543149950L, (long)local2_2);
                        }
                    }
                    local21_11 = v24 ^ v23   ;
                    if (local16_9 == false) ;
                }
                switch (local21_11 ^ local20_10 ^ Nuker.b("c", (int)23042, (long)(6535056041043605549L ^ local2_2))) {
                    case 3: {
                        continue;
                    }
                    case 2: {
                        continue block45;
                    }
                    case 5: {
                        continue;
                    }
                    case 4: {
                        continue block47;
                    }
                    case 1: 

                    {
                        v26 = new Object[1];
                        v26[0] = local12_7;
                        local17_12 = this.mode1(v26).iterator();
                        break block45;
                    }
                    case 0: {
                        return;
                    }
                    default: {
                        throw null;
                    }
                }
                break;
            }
            break;
        }
        do {
            block68: {
                if (local17_12.hasNext() == false) return;
                local18_13 = (wX)local17_12.next();
                local19_14 = an.L.j().R(local18_13);
                try {
                    try {
                        v27 = this;
                        if (local16_9 == false) break block68;
                        v28 = new Object[3];
                        v28[2] = local19_14;
                        v28[1] = local4_3;
                        v28[0] = local18_13;
                        if (!v27.a(v28)) continue;
                    }
                    catch (Pl v29) {
                        throw Nuker.c("\u00c9", (Object)v29, (long)5773680129543149950L, (long)local2_2);
                    }
                    v27 = this;
                }
                catch (Pl v30) {
                    throw Nuker.c("\u00c9", (Object)v30, (long)5773680129543149950L, (long)local2_2);
                }
            }
            try {
                try {
                    v31 = new Object[3];
                    v31[2] = this.K(new Object[]{local18_13});
                    v31[1] = local8_5;
                    v31[0] = local18_13;
                    v32 = v27.I(v31);
                    if (local16_9 == false || !v32) continue;
                }
                catch (Pl v33) {
                    throw Nuker.c("\u00c9", (Object)v33, (long)5773680129543149950L, (long)local2_2);
                }
                v32 = _P.j().j(eK.W((wX)local18_13, (iq)iq.w).R(true));
            }
            catch (Pl v34) {
                throw Nuker.c("\u00c9", (Object)v34, (long)5773680129543149950L, (long)local2_2);
            }
        } while (local16_9 != false);
    }

    @EventHandler
    public void R(Yt event) {
        block30: {
            boolean bl;
            long l;
            long l2;
            block29: {
                Nuker u42;
                CallSite callSite;
                block27: {
                    block28: {
                        block26: {
                            block31: {
                                block25: {
                                    boolean bl2;
                                    block24: {
                                        l2 = ab ^ 0x60088C34C10L;
                                        l = l2 ^ 0x4CD5119C7FA4L;
                                        callSite = Nuker.c("\u00c9", (long)3711447624449033108L, (long)l2);
                                        try {
                                            try {
                                                try {
                                                    bl2 = ia.N().M().r();
                                                    if (callSite != false) break block24;
                                                    if (!bl2) break block25;
                                                }
                                                catch (Pl pl) {
                                                    throw Nuker.c("\u00c9", (Object)((Object)pl), (long)3711563717795248860L, (long)l2);
                                                }
                                                u42 = this;
                                                if (callSite != false) break block26;
                                            }
                                            catch (Pl pl) {
                                                throw Nuker.c("\u00c9", (Object)((Object)pl), (long)3711563717795248860L, (long)l2);
                                            }
                                            bl2 = u42.k();
                                        }
                                        catch (Pl pl) {
                                            throw Nuker.c("\u00c9", (Object)((Object)pl), (long)3711563717795248860L, (long)l2);
                                        }
                                    }
                                    if (bl2) break block31;
                                }
                                return;
                            }
                            u42 = this;
                        }
                        try {
                            try {
                                if (callSite != false) break block27;
                                if (!u42.k.P()) break block28;
                            }
                            catch (Pl pl) {
                                throw Nuker.c("\u00c9", (Object)((Object)pl), (long)3711563717795248860L, (long)l2);
                            }
                            return;
                        }
                        catch (Pl pl) {
                            throw Nuker.c("\u00c9", (Object)((Object)pl), (long)3711563717795248860L, (long)l2);
                        }
                    }
                    u42 = this;
                }
                try {
                    if (u42.q == null) {
                        return;
                    }
                }
                catch (Pl pl) {
                    throw Nuker.c("\u00c9", (Object)((Object)pl), (long)3711563717795248860L, (long)l2);
                }
                i9 i92 = yt.W();
                wX wX2 = yt.I();
                try {
                    try {
                        bl = wX2.equals((Object)this.state2.H());
                        if (callSite != false) break block29;
                        if (!bl) break block30;
                    }
                    catch (Pl pl) {
                        throw Nuker.c("\u00c9", (Object)((Object)pl), (long)3711563717795248860L, (long)l2);
                    }
                    bl = i92.m();
                }
                catch (Pl pl) {
                    throw Nuker.c("\u00c9", (Object)((Object)pl), (long)3711563717795248860L, (long)l2);
                }
            }
            try {
                if (bl) {
                    this.state2 = null;
                    this.timer1.W();
                    Object[] objectArray = new Object[1];
                    objectArray[0] = l;
                    this.state2 = this.T(objectArray);
                }
            }
            catch (Pl pl) {
                throw Nuker.c("\u00c9", (Object)((Object)pl), (long)3711563717795248860L, (long)l2);
            }
        }
    }

    @EventHandler
    public void O(Yh event) {
        block22: {
            block21: {
                block19: {
                    block20: {
                        local2_2 = Nuker.ab ^ 1870324738189L;
                        local4_3 = local2_2 ^ 82905239231289L;
                        local6_4 = Nuker.c("\u00c9", (long)-2946284065155094775L, (long)local2_2);
                        try {
                            if (!this.option9()) {
                                return;
                            }
                        }
                        catch (Pl v0) {
                            throw Nuker.c("\u00c9", (Object)v0, (long)-2945608991463432639L, (long)local2_2);
                        }
                        try {
                            if (local1_1.b() != LD.z) {
                                return;
                            }
                        }
                        catch (Pl v1) {
                            throw Nuker.c("\u00c9", (Object)v1, (long)-2945608991463432639L, (long)local2_2);
                        }
                        try {
                            if (!this.mode2.L(1)) {
                                return;
                            }
                        }
                        catch (Pl v2) {
                            throw Nuker.c("\u00c9", (Object)v2, (long)-2945608991463432639L, (long)local2_2);
                        }
                        if (local1_1.W() != this.keybind1.n()) break block22;
                        local7_5 = an.L.m();
                        try {
                            v3 = local7_5;
                            if (local6_4 != false) break block19;
                            if (v3 != null) break block20;
                        }
                        catch (Pl v4) {
                            throw Nuker.c("\u00c9", (Object)v4, (long)-2945608991463432639L, (long)local2_2);
                        }
                        return;
                    }
                    v3 = local7_5;
                }
                try {
                    try {
                        if (local6_4 != false) break block21;
                        if (v3.z() == IC.A) {
                        }

                    }
                    catch (Pl v5) {
                        throw Nuker.c("\u00c9", (Object)v5, (long)-2945608991463432639L, (long)local2_2);
                    }
                    v3 = local7_5;
                }
                catch (Pl v6) {
                    throw Nuker.c("\u00c9", (Object)v6, (long)-2945608991463432639L, (long)local2_2);
                }
            }
            local8_6 = (lz)v3;
            try {
                this.state1 = an.L.j().R(local8_6.b()).O();
                v7 = new Object[1];
                v7[0] = local4_3;
                this.state2 = this.T(v7);
                if (local6_4 == false) break block22;

                

                this.state1 = null;
            }
            catch (Pl v8) {
                throw Nuker.c("\u00c9", (Object)v8, (long)-2945608991463432639L, (long)local2_2);
            }
        }
    }

    @Nullable
    public oD f(cC value) {
        
        
        
        return null;
    }

    public void x(cC x, J b, Dw c) {
        block26: {
            Nuker u42;
            long l;
            block25: {
                CallSite callSite;
                long l2;
                block24: {
                    Object object;
                    block22: {
                        block23: {
                            block20: {
                                block21: {
                                    l2 = ab ^ 0x7DE6A9CFC674L;
                                    l = l2 ^ 0x418B7D3BEB46L;
                                    callSite = Nuker.c("\u00c9", (long)-5051404815678305808L, (long)l2);
                                    try {
                                        if (cC2 == cC.W) {
                                            this.component2.X(dw.k());
                                            return;
                                        }
                                    }
                                    catch (Pl pl) {
                                        throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-5051239503048118088L, (long)l2);
                                    }
                                    try {
                                        try {
                                            object = this;
                                            if (callSite != false) break block20;
                                            if (object.k()) break block21;
                                        }
                                        catch (Pl pl) {
                                            throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-5051239503048118088L, (long)l2);
                                        }
                                        return;
                                    }
                                    catch (Pl pl) {
                                        throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-5051239503048118088L, (long)l2);
                                    }
                                }
                                object = this;
                            }
                            try {
                                try {
                                    if (callSite != false) break block22;
                                    if (object.q != null) break block23;
                                }
                                catch (Pl pl) {
                                    throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-5051239503048118088L, (long)l2);
                                }
                                return;
                            }
                            catch (Pl pl) {
                                throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-5051239503048118088L, (long)l2);
                            }
                        }
                        try {
                            u42 = this;
                            if (callSite != false) break block24;
                            object = u42.f.f();
                        }
                        catch (Pl pl) {
                            throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-5051239503048118088L, (long)l2);
                        }
                    }
                    try {
                        if (((Boolean)object).booleanValue()) {
                            BW.S((wX)this.state2.H(), (pD)this.color1.C(), (pD)this.color2.C(), (boolean)((Boolean)this.toggle2.f()));
                        }
                    }
                    catch (Pl pl) {
                        throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-5051239503048118088L, (long)l2);
                    }
                    u42 = this;
                }
                try {
                    try {
                        if (callSite != false) break block25;
                        if (!u42.d.P()) break block26;
                    }
                    catch (Pl pl) {
                        throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-5051239503048118088L, (long)l2);
                    }
                    u42 = this;
                }
                catch (Pl pl) {
                    throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-5051239503048118088L, (long)l2);
                }
            }
            Object[] objectArray = new Object[1];
            objectArray[0] = l;
            u42.x(objectArray);
        }
    }

    private Rp T(Object[] args) {
        long l = (Long)objectArray[0];
        long l2 = l = ab ^ l;
        long l3 = l2 ^ 0x5C1F6DD6A3A9L;
        long l4 = l2 ^ 0x5C6D97C7035BL;
        long l5 = l2 ^ 0x6CF9673D8B83L;
        long l6 = l2 ^ 0x75B8ADFBE688L;
        int n = (int)(l6 >>> 48);
        long l7 = l6 << 16 >>> 16;
        long l8 = l2 ^ 0x2FE15CE2B43L;
        Object[] objectArray2 = new Object[1];
        objectArray2[0] = l5;
        Iterator iterator = this.mode1(objectArray2).iterator();
        CallSite callSite = Nuker.c("\u00c9", (long)3726327100268258327L, (long)l);
        block10: while (true) {
            Object object = iterator.hasNext();
            while (object) {
                Object object2;
                block18: {
                    block17: {
                        Nuker u42;
                        wX wX2;
                        block15: {
                            block16: {
                                block14: {
                                    wX2 = (wX)iterator.next();
                                    try {
                                        Object[] objectArray3 = new Object[3];
                                        objectArray3[2] = l8;
                                        objectArray3[1] = this.K(new Object[]{wX2});
                                        objectArray3[0] = wX2;
                                        object = this.W(objectArray3);
                                        if (1L <= l) {
                                            if (object) break block14;
                                            object = callSite;
                                        }
                                        if (l < 1L) continue;
                                        if (object) continue block10;
                                    }
                                    catch (Pl pl) {
                                        throw Nuker.c("\u00c9", (Object)((Object)pl), (long)3726167189108816616L, (long)l);
                                    }
                                }
                                i9 i92 = an.L.j().R(wX2);
                                try {
                                    try {
                                        u42 = this;
                                        if (callSite == false) break block15;
                                        Object[] objectArray4 = new Object[3];
                                        objectArray4[2] = i92;
                                        objectArray4[1] = l3;
                                        objectArray4[0] = wX2;
                                        if (u42.a(objectArray4)) break block16;
                                    }
                                    catch (Pl pl) {
                                        throw Nuker.c("\u00c9", (Object)((Object)pl), (long)3726167189108816616L, (long)l);
                                    }
                                    object = callSite;
                                    if (0L > l) continue;
                                    if (object) continue block10;
                                }
                                catch (Pl pl) {
                                    throw Nuker.c("\u00c9", (Object)((Object)pl), (long)3726167189108816616L, (long)l);
                                }
                            }
                            u42 = this;
                        }
                        Object[] objectArray5 = new Object[3];
                        objectArray5[2] = l7;
                        objectArray5[1] = (int)((char)n);
                        objectArray5[0] = wX2;
                        Rp rp = u42.u(objectArray5);
                        try {
                            try {
                                if (rp == null) break block17;
                                Object[] objectArray6 = new Object[3];
                                objectArray6[2] = rp.U();
                                objectArray6[1] = l4;
                                objectArray6[0] = wX2;
                                object2 = this.timer1(objectArray6);
                                if (l <= 0L) break block18;
                                if (object2 == false) break block17;
                            }
                            catch (Pl pl) {
                                throw Nuker.c("\u00c9", (Object)((Object)pl), (long)3726167189108816616L, (long)l);
                            }
                            return rp;
                        }
                        catch (Pl pl) {
                            throw Nuker.c("\u00c9", (Object)((Object)pl), (long)3726167189108816616L, (long)l);
                        }
                    }
                    object2 = callSite;
                }
                if (object2 != false) continue block10;
            }
            if (1L <= l) break;
        }
        return null;
    }

    private void Y(Object[] args) {
        long l = (Long)objectArray[0];
        long l2 = (l = ab ^ l) ^ 0x63C083785C56L;
        int n = (int)(l2 >>> 48);
        long l3 = l2 << 16 >>> 16;
        Object[] objectArray2 = new Object[3];
        objectArray2[2] = l3;
        objectArray2[1] = (int)((char)n);
        objectArray2[0] = this.state2.H();
        Rp rp = this.slider8(objectArray2);
        try {
            if (rp != null) {
                this.state2 = rp;
            }
        }
        catch (Pl pl) {
            throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-8545554827302125514L, (long)l);
        }
    }

    private Rp u(Object[] args) {
        block54: {
            block43: {
                block53: {
                    block44: {
                        block46: {
                            block45: {
                                block42: {
                                    block37: {
                                        block38: {
                                            local3_2 = (Long)local1_1[2];
                                            local5_3 = (wX)local1_1[0];
                                            local2_4 = (Integer)local1_1[1];
                                            local6_5 = ((long)local2_4 << 48 | local3_2 << 16 >>> 16) ^ Nuker.ab;
                                            local9_6 = an.L.B().M();
                                            local10_7 = new ArrayList<mz>();
                                            local11_8 = so.E((i9)an.L.j().R(local5_3), (wX)local5_3).c().iterator();
                                            local8_10 = Nuker.c("\u00c9", (long)-6148103301936768328L, (long)local6_5);
                                            while (local11_8.hasNext()) {
                                                block39: {
                                                    block40: {
                                                        block41: {
                                                            local12_11 = (W5)local11_8.next();
                                                            v0    = local8_10;
                                                            if (local3_2 <= 0L) break block37;
                                                            if (v0    != false) break block38;
                                                            local13_12 = local12_11.N((double)local5_3.W(), (double)local5_3.O(), (double)local5_3.S());
                                                            try {
                                                                try {
                                                                    v1 = local8_10;
                                                                    if (local2_4 < 0) break block39;
                                                                    if (v1 != false) break block40;
                                                                    v2 = local13_12.r(local9_6);
                                                                    if (local3_2 < 1L) break block40;
                                                                    if (v2) break block41;
                                                                }
                                                                catch (Pl v3) {
                                                                    throw Nuker.c("\u00c9", (Object)v3, (long)-6147933676927818768L, (long)local6_5);
                                                                }
                                                                local10_7.add(E.u((mz)local9_6, (W5)local13_12));
                                                            }
                                                            catch (Pl v4) {
                                                                throw Nuker.c("\u00c9", (Object)v4, (long)-6147933676927818768L, (long)local6_5);
                                                            }
                                                        }
                                                        v2 = local10_7.addAll(OT.A((mz)local9_6, (W5)local13_12, (int)Nuker.b("c", (int)20054, (long)(3818381804740302564L ^ local6_5))));
                                                    }
                                                    v1 = local8_10;
                                                }
                                                if (v1 == false) continue;
                                            }
                                            if (local2_4 >= 0) {
                                                local10_7.sort(Comparator.comparingDouble((ToDoubleFunction<mz>)null));
                                            }
                                        }
                                        v0    = (CallSite)this.groupOption1.P();
                                    }
                                    v5    = local17_15    = v0   ;
                                    try {
                                        if (local8_10 != false) break block42;
                                        if (v5    == false) {
                                        }

                                    }
                                    catch (Pl v6) {
                                        throw Nuker.c("\u00c9", (Object)v6, (long)-6147933676927818768L, (long)local6_5);
                                    }
                                    local18_16    = (CallSite)(local17_15    ^ Nuker.b("c", (int)4413, (long)(970613411891644848L ^ local6_5)));
                                    try {
                                        v7    = local8_10;
                                        if (local2_4 < 0) break block43;
                                        if (v7    == false) break block44;

                                        

                                        v5    = (CallSite)(local17_15    ^ Nuker.b("c", (int)14676, (long)(2005422184380637638L ^ local6_5)));
                                    }
                                    catch (Pl v8) {
                                        throw Nuker.c("\u00c9", (Object)v8, (long)-6147933676927818768L, (long)local6_5);
                                    }
                                }
                                local18_16    = v5   ;
                                try {
                                    v7    = local8_10;
                                    if (local2_4 < 0) break block43;
                                    if (v7    == false) break block44;

                                    

                                    while (true) {
                                        v9 = this.groupOption3(new Object[]{local5_3});
                                        if (local8_10 != false) break block45;
                                        if (local2_4 < 0) break block46;
                                        break;
                                    }
                                }
                                catch (Pl v10) {
                                    throw Nuker.c("\u00c9", (Object)v10, (long)-6147933676927818768L, (long)local6_5);
                                }
                                v11    = v9;
                                v12    = v9;
                                if (0L > local3_2) {}
                                local17_15    = (CallSite)v11   ;
                                if (!v12   ) {}
                                v13    = (int)local17_15   ;
                                v14 = 18308;
                                v15 = 8473802085238267701L ^ local6_5;
                                if (1L >= local3_2) break block53;
                                local18_16    = (CallSite)(v13    ^ Nuker.b("c", (int)v14, (long)v15));
                                try {
                                    if (local8_10 == false) break block44;

                                    

                                    v12    = local17_15   ;
                                    v11    = Nuker.b("c", (int)11056, (long)(4072631023285744557L ^ local6_5));

                                    

                                    v9 = v12    ^ v11   ;
                                }
                                catch (Pl v16) {
                                    throw Nuker.c("\u00c9", (Object)v16, (long)-6147933676927818768L, (long)local6_5);
                                }
                            }
                            local18_16    = (CallSite)v9;
                            v7    = local8_10;
                        }
                        if (local2_4 < 0) break block43;
                        if (v7    != false) ;
                    }
                    v13    = local18_16    ^ local17_15   ;
                    v14 = 14676;
                    v15 = 2005422184380637638L ^ local6_5;
                }
                v7    = (CallSite)(v13    ^ Nuker.b("c", (int)v14, (long)v15));
            }
            switch (v7   ) {
                case 2: {
                    continue;
                }
                case 0:
                case 1: 

                {
                    v17 = true;

                }
                case 3: {
                    v17 = false;

                    

                    local11_9 = v17;
                    local12_11 = local10_7.iterator();
                    break block54;
                }
            }
            throw null;
        }
        while (local12_11.hasNext()) {
            block52: {
                block51: {
                    block50: {
                        block47: {
                            block55: {
                                block49: {
                                    block48: {
                                        local13_14 = (mz)local12_11.next();
                                        local14_17 = y_.Q((mz)local9_6, (mz)F2.B((mz)local9_6, (mz)local13_14), (E3)E3.t, (gA)gA.a, (SI)an.L.B());
                                        try {
                                            v18 = local15_18 = local11_9 != false ? F2.M((y_)local14_17, (wX)local5_3) : an.L.j().m(local14_17);
                                        }
                                        catch (Pl v19) {
                                            throw Nuker.c("\u00c9", (Object)v19, (long)-6147933676927818768L, (long)local6_5);
                                        }
                                        if (local2_4 < 0) break block47;
                                        try {
                                            try {
                                                try {
                                                    if (!local11_9) break block47;
                                                    v20 = local15_18;
                                                    if (local8_10 != false) break block48;
                                                }
                                                catch (Pl v21) {
                                                    throw Nuker.c("\u00c9", (Object)v21, (long)-6147933676927818768L, (long)local6_5);
                                                }
                                                if (v20.z() != IC.A) break block49;
                                            }
                                            catch (Pl v22) {
                                                throw Nuker.c("\u00c9", (Object)v22, (long)-6147933676927818768L, (long)local6_5);
                                            }
                                            v20 = local15_18;
                                        }
                                        catch (Pl v23) {
                                            throw Nuker.c("\u00c9", (Object)v23, (long)-6147933676927818768L, (long)local6_5);
                                        }
                                    }
                                    v24 = v20.w();
                                    break block55;
                                }
                                v24 = iq.C((double)(local13_14.l - (double)local5_3.W() - 0.5), (double)(local13_14.W - (double)local5_3.O() - 0.5), (double)(local13_14.T - (double)local5_3.S() - 0.5));
                            }
                            local16_19 = v24;
                            return new Rp(local5_3, local13_14, local16_19);
                        }
                        try {
                            try {
                                v25 = local15_18;
                                if (local2_4 < 0 || local8_10 != false) break block50;
                                if (v25.z() != IC.A) break block51;
                            }
                            catch (Pl v26) {
                                throw Nuker.c("\u00c9", (Object)v26, (long)-6147933676927818768L, (long)local6_5);
                            }
                            v25 = local15_18;
                        }
                        catch (Pl v27) {
                            throw Nuker.c("\u00c9", (Object)v27, (long)-6147933676927818768L, (long)local6_5);
                        }
                    }
                    try {
                        v28    = v25.b().equals((Object)local5_3);
                        if (local3_2 <= 1L) break block52;
                        if (v28   ) {
                            return new Rp(local5_3, local15_18.D(), local15_18.w());
                        }
                    }
                    catch (Pl v29) {
                        throw Nuker.c("\u00c9", (Object)v29, (long)-6147933676927818768L, (long)local6_5);
                    }
                }
                v28    = local8_10;
            }
            if (!v28   ) continue;
        }
        return null;
    }

    private List N(Object[] args) {
        long l = (Long)objectArray[0];
        long l2 = l = ab ^ l;
        long l3 = l2 ^ 0x735675C385F6L;
        long l4 = l2 ^ 0x20539BB6E339L;
        mz mz2 = an.L.B().M();
        Object[] objectArray2 = new Object[1];
        objectArray2[0] = l4;
        return wX.U((W5)this.m(objectArray2)).map(wX::D).sorted(Comparator.comparing(wX2 -> {
            boolean bl;
            block2: {
                block3: {
                    l3 = ab ^ l3;
                    CallSite callSite = Nuker.c("\u00c9", (long)4450556361072749154L, (long)l3);
                    try {
                        bl = this.groupOption3(new Object[]{wX2});
                        if (callSite == false) break block2;
                        if (bl) break block3;
                    }
                    catch (Pl pl) {
                        throw Nuker.c("\u00c9", (Object)((Object)pl), (long)4450434933352428701L, (long)l3);
                    }
                    bl = true;
                    break block2;
                }
                bl = false;
            }
            return bl;
        }).thenComparingDouble(wX2 -> mz2.Q(this.K(new Object[]{wX2})))).toList();
    }

    private W5 m(Object[] args) {
        Object object;
        block6: {
            block7: {
                CallSite callSite;
                wX wX2;
                long l;
                block4: {
                    block5: {
                        l = (Long)objectArray[0];
                        l = ab ^ l;
                        wX2 = an.L.B().b();
                        callSite = Nuker.c("\u00c9", (long)6560863311618755757L, (long)l);
                        try {
                            object = this;
                            if (callSite == false) break block4;
                            if (!object.D.P()) break block5;
                        }
                        catch (Pl pl) {
                            throw Nuker.c("\u00c9", (Object)((Object)pl), (long)6560704501831995986L, (long)l);
                        }
                        int n = Math.max(Math.max(this.slider4.c(), this.slider5.c()), Math.max(this.slider6.c(), this.slider7.c()));
                        return new W5((double)(wX2.W() - n), (double)(wX2.O() - this.slider3.c()), (double)(wX2.S() - n), (double)(wX2.W() + n), (double)(wX2.O() + this.slider2.c()), (double)(wX2.S() + n));
                    }
                    object = this;
                }
                try {
                    if (callSite == false) break block6;
                    if (!object.L.P()) break block7;
                }
                catch (Pl pl) {
                    throw Nuker.c("\u00c9", (Object)((Object)pl), (long)6560704501831995986L, (long)l);
                }
                int n = (int)Math.round((Double)this.slider1.f()) - 1;
                return new W5((double)(wX2.W() - n), (double)(wX2.O() - n), (double)(wX2.S() - n), (double)(wX2.W() + n), (double)(wX2.O() + n), (double)(wX2.S() + n));
            }
            object = this.slider1.f();
        }
        double d = (Double)object * 2.0;
        return W5.u((mz)an.L.B().M(), (double)d, (double)d, (double)d);
    }

    private boolean I(Object[] args) {
        Nuker u42;
        long l;
        wX wX2;
        mz mz2;
        block4: {
            block5: {
                long l2 = (Long)objectArray[1];
                mz2 = (mz)objectArray[2];
                wX2 = (wX)objectArray[0];
                l = (l2 = ab ^ l2) ^ 0xC9EF3775788L;
                CallSite callSite = Nuker.c("\u00c9", (long)5727906520128018652L, (long)l2);
                try {
                    try {
                        u42 = this;
                        if (callSite == false) break block4;
                        if (u42.Z.g(mz2)) break block5;
                    }
                    catch (Pl pl) {
                        throw Nuker.c("\u00c9", (Object)((Object)pl), (long)5727751008075023907L, (long)l2);
                    }
                    return false;
                }
                catch (Pl pl) {
                    throw Nuker.c("\u00c9", (Object)((Object)pl), (long)5727751008075023907L, (long)l2);
                }
            }
            u42 = this;
        }
        Object[] objectArray2 = new Object[3];
        objectArray2[2] = l;
        objectArray2[1] = mz2;
        objectArray2[0] = wX2;
        return u42.W(objectArray2);
    }

    private boolean W(Object[] args) {
        boolean bl;
        block13: {
            int n;
            int n2;
            int n3;
            long l;
            block14: {
                boolean bl2;
                block15: {
                    block16: {
                        CallSite callSite;
                        long l2;
                        wX wX2;
                        block12: {
                            boolean bl3;
                            block11: {
                                wX2 = (wX)objectArray[0];
                                l2 = (Long)objectArray[2];
                                l = (l2 = ab ^ l2) ^ 0x7325B72885D0L;
                                callSite = Nuker.c("\u00c9", (long)7450919539964041075L, (long)l2);
                                try {
                                    try {
                                        bl3 = this.option1.P();
                                        if (callSite != false) break block11;
                                        if (!bl3) break block12;
                                    }
                                    catch (Pl pl) {
                                        throw Nuker.c("\u00c9", (Object)((Object)pl), (long)7450450916462538299L, (long)l2);
                                    }
                                    bl3 = E.U((mz)((mz)objectArray[1]), (float)this.slider1.O());
                                }
                                catch (Pl pl) {
                                    throw Nuker.c("\u00c9", (Object)((Object)pl), (long)7450450916462538299L, (long)l2);
                                }
                            }
                            return bl3;
                        }
                        wX wX3 = an.L.B().b();
                        n3 = wX2.W() - wX3.W();
                        n2 = wX2.O() - wX3.O();
                        n = wX2.S() - wX3.S();
                        try {
                            bl = this.option2.P();
                            if (callSite != false) break block13;
                            if (!bl) break block14;
                        }
                        catch (Pl pl) {
                            throw Nuker.c("\u00c9", (Object)((Object)pl), (long)7450450916462538299L, (long)l2);
                        }
                        int n4 = Math.max(Math.max(Math.abs(n3), Math.abs(n2)), Math.abs(n));
                        try {
                            try {
                                int n5 = n4;
                                if (l2 < 3892186238959451245L) {
                                    if (callSite != false) break block15;
                                    long l3 = (long)n5 - Math.round((Double)this.slider1.f());
                                    n5 = l3 == 0L ? 0 : (l3 < 0L ? -1 : 1);
                                }
                                if (n5 >= 0) break block16;
                            }
                            catch (Pl pl) {
                                throw Nuker.c("\u00c9", (Object)((Object)pl), (long)7450450916462538299L, (long)l2);
                            }
                            bl2 = true;
                            break block15;
                        }
                        catch (Pl pl) {
                            throw Nuker.c("\u00c9", (Object)((Object)pl), (long)7450450916462538299L, (long)l2);
                        }
                    }
                    bl2 = false;
                }
                return bl2;
            }
            Object[] objectArray2 = new Object[11];
            objectArray2[10] = this.slider7.c();
            objectArray2[9] = this.slider6.c();
            objectArray2[8] = this.slider5.c();
            objectArray2[7] = this.slider4.c();
            objectArray2[6] = this.slider3.c();
            objectArray2[5] = this.slider2.c();
            objectArray2[4] = iq.l((double)an.L.B().a());
            objectArray2[3] = n;
            objectArray2[2] = l;
            objectArray2[1] = n2;
            objectArray2[0] = n3;
            bl = Nuker.p(objectArray2);
        }
        return bl;
    }

    static boolean p(Object[] args) {
        int n;
        int n2;
        block24: {
            CallSite callSite;
            int n3;
            int n4;
            long l;
            int n5;
            block23: {
                int n6;
                block22: {
                    int n7;
                    int n8;
                    int n9;
                    block21: {
                        int n10;
                        block20: {
                            int n11 = (Integer)objectArray[5];
                            iq iq2 = (iq)objectArray[4];
                            int n12 = (Integer)objectArray[1];
                            n5 = (Integer)objectArray[9];
                            n9 = (Integer)objectArray[7];
                            int n13 = (Integer)objectArray[3];
                            int n14 = (Integer)objectArray[6];
                            n8 = (Integer)objectArray[8];
                            int n15 = (Integer)objectArray[0];
                            l = (Long)objectArray[2];
                            n4 = (Integer)objectArray[10];
                            l = ab ^ l;
                            n3 = n15 * iq2.K() + n13 * iq2.V();
                            n7 = -n15 * iq2.V() + n13 * iq2.K();
                            callSite = Nuker.c("\u00c9", (long)-7122765033967964877L, (long)l);
                            try {
                                try {
                                    try {
                                        n2 = n12;
                                        n10 = n14;
                                        if (callSite != false) break block20;
                                        if (n2 < -n10) return 0 != 0;
                                    }
                                    catch (Pl pl) {
                                        throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-7123163494883699589L, (long)l);
                                    }
                                    n2 = n12;
                                    if (1L > l || callSite != false) break block21;
                                }
                                catch (Pl pl) {
                                    throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-7123163494883699589L, (long)l);
                                }
                                n10 = n11;
                            }
                            catch (Pl pl) {
                                throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-7123163494883699589L, (long)l);
                            }
                        }
                        if (n2 > n10) return 0 != 0;
                        n2 = n7;
                    }
                    try {
                        try {
                            try {
                                int n16 = n9;
                                if (l >= 0L) {
                                    if (callSite != false) break block22;
                                    n16 = -n16;
                                }
                                if (n2 < n16) return 0 != 0;
                            }
                            catch (Pl pl) {
                                throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-7123163494883699589L, (long)l);
                            }
                            n2 = n7;
                            if (1L >= l || callSite != false) break block23;
                        }
                        catch (Pl pl) {
                            throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-7123163494883699589L, (long)l);
                        }
                        n6 = n8;
                    }
                    catch (Pl pl) {
                        throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-7123163494883699589L, (long)l);
                    }
                }
                if (n2 > n6) return 0 != 0;
                n2 = n3;
            }
            try {
                try {
                    try {
                        int n17 = n4;
                        if (0L < l) {
                            if (callSite != false) break block24;
                            n17 = -n17;
                        }
                        if (n2 < n17) return 0 != 0;
                    }
                    catch (Pl pl) {
                        throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-7123163494883699589L, (long)l);
                    }
                    n2 = n3;
                    if (callSite != false) return n2 != 0;
                }
                catch (Pl pl) {
                    throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-7123163494883699589L, (long)l);
                }
                n = n5;
            }
            catch (Pl pl) {
                throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-7123163494883699589L, (long)l);
            }
        }
        if (n2 > n) return 0 != 0;
        return 1 != 0;
    }

    private mz K(Object[] args) {
        return a.E.u(an.L.B().M(), new W5((wX)args[0]));
    }

    private boolean l(Object[] args) {
        return an.L.B().r().r(new W5((wX) args[0]));
    }

    private boolean a(Object[] args) {
        block73: {
            block74: {
                block76: {
                    block75: {
                        block72: {
                            block70: {
                                block71: {
                                    block68: {
                                        block69: {
                                            block67: {
                                                block66: {
                                                    block64: {
                                                        block65: {
                                                            block62: {
                                                                block63: {
                                                                    block60: {
                                                                        block61: {
                                                                            block59: {
                                                                                block57: {
                                                                                    block58: {
                                                                                        block55: {
                                                                                            block56: {
                                                                                                block53: {
                                                                                                    block54: {
                                                                                                        local4_2 = (wX)local1_1[0];
                                                                                                        local2_3 = (Long)local1_1[1];
                                                                                                        local5_4 = (i9)local1_1[2];
                                                                                                        local6_5 = (local2_3 = Nuker.ab ^ local2_3) ^ 37839026191310L;
                                                                                                        local8_6 = Nuker.c("\u00c9", (long)-1185390936775303271L, (long)local2_3);
                                                                                                        try {
                                                                                                            try {
                                                                                                                try {
                                                                                                                    v0 = local5_4.m();
                                                                                                                    if (local8_6 != false) break block53;
                                                                                                                    if (v0) break block54;
                                                                                                                }
                                                                                                                catch (Pl v1) {
                                                                                                                    throw Nuker.c("\u00c9", (Object)v1, (long)-1184711396065859887L, (long)local2_3);
                                                                                                                }
                                                                                                                v2 = local5_4.p().T();
                                                                                                                if (local2_3 <= 0L || local8_6 != false) break block55;
                                                                                                            }
                                                                                                            catch (Pl v3) {
                                                                                                                throw Nuker.c("\u00c9", (Object)v3, (long)-1184711396065859887L, (long)local2_3);
                                                                                                            }
                                                                                                            if (v2) break block56;
                                                                                                        }
                                                                                                        catch (Pl v4) {
                                                                                                            throw Nuker.c("\u00c9", (Object)v4, (long)-1184711396065859887L, (long)local2_3);
                                                                                                        }
                                                                                                    }
                                                                                                    v0 = false;
                                                                                                }
                                                                                                return v0;
                                                                                            }
                                                                                            try {
                                                                                                v5 = this;
                                                                                                if (1L > local2_3 || local8_6 != false) break block57;
                                                                                                v2 = v5.j.P();
                                                                                            }
                                                                                            catch (Pl v6) {
                                                                                                throw Nuker.c("\u00c9", (Object)v6, (long)-1184711396065859887L, (long)local2_3);
                                                                                            }
                                                                                        }
                                                                                        try {
                                                                                            try {
                                                                                                try {
                                                                                                    if (!v2) break block58;
                                                                                                    v7 = local4_2.O();
                                                                                                    if (1L > local2_3 || local8_6 != false) break block59;
                                                                                                }
                                                                                                catch (Pl v8) {
                                                                                                    throw Nuker.c("\u00c9", (Object)v8, (long)-1184711396065859887L, (long)local2_3);
                                                                                                }
                                                                                                if (!((double)v7 < an.L.B().a())) break block58;
                                                                                            }
                                                                                            catch (Pl v9) {
                                                                                                throw Nuker.c("\u00c9", (Object)v9, (long)-1184711396065859887L, (long)local2_3);
                                                                                            }
                                                                                            return false;
                                                                                        }
                                                                                        catch (Pl v10) {
                                                                                            throw Nuker.c("\u00c9", (Object)v10, (long)-1184711396065859887L, (long)local2_3);
                                                                                        }
                                                                                    }
                                                                                    v5 = this;
                                                                                }
                                                                                try {
                                                                                    v11 = local8_6;
                                                                                    if (local2_3 >= 1L) {
                                                                                        if (v11 != false) break block60;
                                                                                        v7 = (int)v5.U.P();
                                                                                    }

                                                                                }
                                                                                catch (Pl v12) {
                                                                                    throw Nuker.c("\u00c9", (Object)v12, (long)-1184711396065859887L, (long)local2_3);
                                                                                }
                                                                            }
                                                                            try {
                                                                                try {
                                                                                    if (v7 == 0) break block61;
                                                                                    v13 = TV.o((wX)local4_2, (CNq)yI.s);
                                                                                    if (local8_6 != false) break block62;
                                                                                }
                                                                                catch (Pl v14) {
                                                                                    throw Nuker.c("\u00c9", (Object)v14, (long)-1184711396065859887L, (long)local2_3);
                                                                                }
                                                                                if (v13) break block63;
                                                                            }
                                                                            catch (Pl v15) {
                                                                                throw Nuker.c("\u00c9", (Object)v15, (long)-1184711396065859887L, (long)local2_3);
                                                                            }
                                                                        }
                                                                        v5 = this;
                                                                    }
                                                                    try {
                                                                        try {
                                                                            try {
                                                                                v11 = local8_6;

                                                                                

                                                                                if (v11 != false) break block64;
                                                                                if (!v5.g.P()) break block65;
                                                                            }
                                                                            catch (Pl v16) {
                                                                                throw Nuker.c("\u00c9", (Object)v16, (long)-1184711396065859887L, (long)local2_3);
                                                                            }
                                                                            v17 = TV.o((wX)local4_2, (CNq)yI.b);
                                                                            if (local2_3 < 0L || local8_6 != false) break block66;
                                                                        }
                                                                        catch (Pl v18) {
                                                                            throw Nuker.c("\u00c9", (Object)v18, (long)-1184711396065859887L, (long)local2_3);
                                                                        }
                                                                        if (!v17) break block65;
                                                                    }
                                                                    catch (Pl v19) {
                                                                        throw Nuker.c("\u00c9", (Object)v19, (long)-1184711396065859887L, (long)local2_3);
                                                                    }
                                                                }
                                                                v13 = false;
                                                            }
                                                            return v13;
                                                        }
                                                        v5 = this;
                                                    }
                                                    v17 = v5.l.P();
                                                }
                                                try {
                                                    try {
                                                        v20 = local8_6;
                                                        if (0L < local2_3) {
                                                            if (v20 != false) break block67;
                                                            if (!v17) break block68;
                                                        }

                                                    }
                                                    catch (Pl v21) {
                                                        throw Nuker.c("\u00c9", (Object)v21, (long)-1184711396065859887L, (long)local2_3);
                                                    }
                                                    v17 = an.L.j().d().stream().anyMatch((Predicate<CEs>)null);
                                                }
                                                catch (Pl v22) {
                                                    throw Nuker.c("\u00c9", (Object)v22, (long)-1184711396065859887L, (long)local2_3);
                                                }
                                            }
                                            try {
                                                v20 = local8_6;

                                                

                                                if (v20 != false) break block69;
                                                if (!v17) break block68;
                                            }
                                            catch (Pl v23) {
                                                throw Nuker.c("\u00c9", (Object)v23, (long)-1184711396065859887L, (long)local2_3);
                                            }
                                            v17 = false;
                                        }
                                        return v17;
                                    }
                                    local9_7 = local5_4.O();
                                    try {
                                        try {
                                            try {
                                                try {
                                                    v24 = local5_4.B(CPl.lO);
                                                    if (local8_6 != false) break block70;
                                                    if (!v24) break block71;
                                                }
                                                catch (Pl v25) {
                                                    throw Nuker.c("\u00c9", (Object)v25, (long)-1184711396065859887L, (long)local2_3);
                                                }
                                                v24 = local5_4.V();
                                                if (1L >= local2_3 || local8_6 != false) break block70;
                                            }
                                            catch (Pl v26) {
                                                throw Nuker.c("\u00c9", (Object)v26, (long)-1184711396065859887L, (long)local2_3);
                                            }
                                            if (v24) break block71;
                                        }
                                        catch (Pl v27) {
                                            throw Nuker.c("\u00c9", (Object)v27, (long)-1184711396065859887L, (long)local2_3);
                                        }
                                        return false;
                                    }
                                    catch (Pl v28) {
                                        throw Nuker.c("\u00c9", (Object)v28, (long)-1184711396065859887L, (long)local2_3);
                                    }
                                }
                                try {
                                    v29 = this;
                                    if (local2_3 <= 1L || local8_6 != false) break block72;
                                    v24 = v29.R.P();
                                }
                                catch (Pl v30) {
                                    throw Nuker.c("\u00c9", (Object)v30, (long)-1184711396065859887L, (long)local2_3);
                                }
                            }
                            try {
                                if (v24) {
                                    return this.blockSet1.M(local9_7);
                                }
                            }
                            catch (Pl v31) {
                                throw Nuker.c("\u00c9", (Object)v31, (long)-1184711396065859887L, (long)local2_3);
                            }
                            v29 = this;
                        }
                        try {
                            try {
                                try {
                                    v32 = v29.p.P();
                                    if (local8_6 != false) break block73;
                                    if (!v32) break block74;
                                }
                                catch (Pl v33) {
                                    throw Nuker.c("\u00c9", (Object)v33, (long)-1184711396065859887L, (long)local2_3);
                                }
                                if (local9_7 != this.state1) break block75;
                            }
                            catch (Pl v34) {
                                throw Nuker.c("\u00c9", (Object)v34, (long)-1184711396065859887L, (long)local2_3);
                            }
                            v35 = true;
                            break block76;
                        }
                        catch (Pl v36) {
                            throw Nuker.c("\u00c9", (Object)v36, (long)-1184711396065859887L, (long)local2_3);
                        }
                    }
                    v35 = false;
                }
                return v35;
            }
            v32 = true;
        }
        return v32;
    }

    private void l(Object[] args) {
        long l = (Long)objectArray[0];
        long l2 = (l = ab ^ l) ^ 0x6FFD478FE8E9L;
        _P.l().b(Wc.a((Object)((Object)this)).A(tY.A((CEb)CEb.x, (CEb[])new CEb[]{CEb.W}).E().V(lo.a).Y()).A(() -> {
            boolean bl;
            l2 = ab ^ l2;
            try {
                bl = this.state2 != null;
            }
            catch (Pl pl) {
                throw Nuker.c("\u00c9", (Object)((Object)pl), (long)9216739622157399734L, (long)l2);
            }
            return bl;
        }).n());
    }

    private boolean Q(Object[] args) {
        boolean bl;
        block8: {
            block7: {
                wX wX2;
                Nuker u42;
                CallSite callSite;
                long l;
                long l2;
                block6: {
                    l2 = (Long)objectArray[0];
                    long l3 = l2 = ab ^ l2;
                    long l4 = l3 ^ 0x216E6BC4580CL;
                    l = l3 ^ 0x211C91D5F8FEL;
                    wX wX3 = this.state2.H();
                    callSite = Nuker.c("\u00c9", (long)-4030485983669487611L, (long)l2);
                    try {
                        try {
                            u42 = this;
                            wX2 = wX3;
                            if (callSite != false) break block6;
                            Object[] objectArray2 = new Object[3];
                            objectArray2[2] = an.L.j().R(wX3);
                            objectArray2[1] = l4;
                            objectArray2[0] = wX2;
                            if (!u42.a(objectArray2)) break block7;
                        }
                        catch (Pl pl) {
                            throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-4029740764574973619L, (long)l2);
                        }
                        u42 = this;
                        wX2 = wX3;
                    }
                    catch (Pl pl) {
                        throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-4029740764574973619L, (long)l2);
                    }
                }
                try {
                    Object[] objectArray3 = new Object[3];
                    objectArray3[2] = this.state2.U();
                    objectArray3[1] = l;
                    objectArray3[0] = wX2;
                    bl = u42.I(objectArray3);
                    if (callSite != false) break block8;
                    if (!bl) break block7;
                }
                catch (Pl pl) {
                    throw Nuker.c("\u00c9", (Object)((Object)pl), (long)-4029740764574973619L, (long)l2);
                }
                bl = true;
                break block8;
            }
            bl = false;
        }
        return bl;
    }

    private void x(Object[] args) {
        block21: {
            block23: {
                block22: {
                    block19: {
                        block20: {
                            local2_2 = (Long)local1_1[0];
                            v0 = local2_2 = Nuker.ab ^ local2_2;
                            local4_3 = v0 ^ 55856357366728L;
                            local6_4 = v0 ^ 40360828297494L;
                            local8_5 = v0 ^ 98699334621875L;
                            local10_6 = Nuker.c("\u00c9", (long)3256353740907461265L, (long)local2_2);
                            try {
                                try {
                                    v1 = this;
                                    if (local10_6 == false) break block19;
                                    v2 = new Object[1];
                                    v2[0] = local8_5;
                                    if (v1.Q(v2)) break block20;
                                }
                                catch (Pl v3) {
                                    throw Nuker.c("\u00c9", (Object)v3, (long)3256234374493955182L, (long)local2_2);
                                }
                                v4 = new Object[1];
                                v4[0] = local6_4;
                                this.state2 = this.T(v4);
                                return;
                            }
                            catch (Pl v5) {
                                throw Nuker.c("\u00c9", (Object)v5, (long)3256234374493955182L, (long)local2_2);
                            }
                        }
                        v1 = this;
                    }
                    try {
                        if (!aD.h((aZ)v1.I, (long)this.slider8.c())) {
                            return;
                        }
                    }
                    catch (Pl v6) {
                        throw Nuker.c("\u00c9", (Object)v6, (long)3256234374493955182L, (long)local2_2);
                    }
                    local11_7 = an.L.B().M().F(this.state2.U()) + 0.001;
                    if (0L > local2_2) {}
                    try {
                        try {
                            try {
                                try {
                                    try {
                                        try {
                                            if (local10_6 == false) break block21;

                                            

                                            if (!this.groupOption4.P()) break block22;
                                        }
                                        catch (Pl v7) {
                                            throw Nuker.c("\u00c9", (Object)v7, (long)3256234374493955182L, (long)local2_2);
                                        }
                                        v8 = this;
                                        if (local10_6 == false) break block23;
                                    }
                                    catch (Pl v9) {
                                        throw Nuker.c("\u00c9", (Object)v9, (long)3256234374493955182L, (long)local2_2);
                                    }
                                    if (v8.l(new Object[]{this.state2.H()})) break block22;
                                }
                                catch (Pl v10) {
                                    throw Nuker.c("\u00c9", (Object)v10, (long)3256234374493955182L, (long)local2_2);
                                }
                                v8 = this;
                                if (local10_6 == false) break block23;
                            }
                            catch (Pl v11) {
                                throw Nuker.c("\u00c9", (Object)v11, (long)3256234374493955182L, (long)local2_2);
                            }
                            if (F2.Q((wX)v8.q.H(), (double)local11_7)) break block22;
                        }
                        catch (Pl v12) {
                            throw Nuker.c("\u00c9", (Object)v12, (long)3256234374493955182L, (long)local2_2);
                        }
                        return;
                    }
                    catch (Pl v13) {
                        throw Nuker.c("\u00c9", (Object)v13, (long)3256234374493955182L, (long)local2_2);
                    }
                }
                v8 = this;
            }
            v14 = new Object[1];
            v14[0] = local4_3;
            v8.Y(v14);
            _P.j().j(eK.i((wX)this.state2.H(), (iq)this.state2.E()));
        }
    }

    public bA F() {
        return this.blockSet1;
    }

    public bZ Z() {
        return this.mode1;
    }

    public ri Y() {
        return this.option1;
    }

    public ri a() {
        return this.option2;
    }

    public ri V() {
        return this.option3;
    }

    public bN T() {
        return this.slider1;
    }

    public bN C() {
        return this.slider2;
    }

    public bN F() {
        return this.slider3;
    }

    public bN X() {
        return this.slider4;
    }

    public bN j() {
        return this.slider5;
    }

    public bN d() {
        return this.slider6;
    }

    public bN m() {
        return this.slider7;
    }

    public bN A() {
        return this.slider8;
    }

    public bZ d() {
        return this.mode2;
    }

    public ri J() {
        return this.option4;
    }

    public ri K() {
        return this.option5;
    }

    public ri X() {
        return this.option6;
    }

    public bE V() {
        return this.keybind1;
    }

    public bZ a() {
        return this.mode3;
    }

    public ri d() {
        return this.option7;
    }

    public ri q() {
        return this.option8;
    }

    public ri i() {
        return this.option9;
    }

    public AV J() {
        return this.component1;
    }

    public A5 j() {
        return this.component2;
    }

    public bu z() {
        return this.group1;
    }

    public rR U() {
        return this.groupOption1;
    }

    public rR P() {
        return this.groupOption2;
    }

    public rR M() {
        return this.groupOption3;
    }

    public rR b() {
        return this.groupOption4;
    }

    public bu h() {
        return this.group2;
    }

    public rR I() {
        return this.groupOption5;
    }

    public rR n() {
        return this.groupOption6;
    }

    public AQ V() {
        return this.toggle1;
    }

    public AG r() {
        return this.color1;
    }

    public AG h() {
        return this.color2;
    }

    public AQ l() {
        return this.toggle2;
    }

    public AQ r() {
        return this.toggle3;
    }

    public aZ a() {
        return this.timer1;
    }

    public CNM F() {
        return this.state1;
    }

    public Rp Z() {
        return this.state2;
    }
}

 




