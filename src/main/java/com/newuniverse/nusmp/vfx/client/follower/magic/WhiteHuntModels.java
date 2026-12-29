package com.newuniverse.nusmp.vfx.client.follower.magic;

/** The ice wolf (8 moments of its gallop), the two tusks and the gum of White Hunt. Written by docs/owner/art/follower_rework/v3/magic/models/winter_pack.py out of winter_pack.blend: change it there, not here. */
final class WhiteHuntModels {
    private static final int BASE = 91;
    /** One mesh: {@code frames} times the places of its points, how pale each point is (0-9, 10 = nose and mouth), and for every face four points, their places in the picture and its kind of ice. */
    static final class Shape {
        final int points, faces, frames;
        final float[] at, uv;
        final int[] face;
        final byte[] tone, kind;
        /** Where its points are now ({@link WhiteHuntPack} fills it). Render thread only. */
        final float[] now;
        Shape(String at, String tone, String face, String uv, String kind) {
            points = tone.length(); faces = kind.length(); this.at = numbers(at); frames = this.at.length / points / 3; this.uv = numbers(uv); now = new float[points * 3];
            float[] f = numbers(face); this.face = new int[f.length];
            for (int i = 0; i < f.length; i++) this.face[i] = Math.round(f[i] * 1200);
            this.tone = signs(tone); this.kind = signs(kind);
        }
    }
    private static int sign(char c) { return c - 35 - (c > 92 ? 1 : 0); }
    private static byte[] signs(String s) { byte[] o = new byte[s.length()]; for (int i = 0; i < o.length; i++) o[i] = (byte) sign(s.charAt(i)); return o; }
    static float[] numbers(String s) { float[] o = new float[s.length() / 2]; for (int i = 0; i < o.length; i++) o[i] = (sign(s.charAt(i * 2)) * BASE + sign(s.charAt(i * 2 + 1)) - BASE * BASE / 2) / 1200f; return o; }

    /** The kinds: his eyes (only light), and the ridge the teeth stand in. */
    static final int EYE = 6, GUM_ICE = 7;
    /** Added to the kind of a sheet that is seen from both sides; every other face looks outward. */
    static final int SHEET = 16;
    static final Shape WOLF = new Shape(
            "PPlj@_TCi[@AS7c|?iMjc|?iL^i[@APPl9L-TXhpL#S7d*KrMjd*KrLHhpL#PPmEV^V[i)VlTC^sW0L^^sW0JEi)VlPPp'^+W>k-^lSK__`GMU__`GIck-^lPPq1k@Uon8j|SvgNj/M+gNj/K2n8j|PPo,o`TXlJo/SVh5n@MJh5n@LHlJo/PPk]s$S,jSreR_gWqxNB"
            + "gWqxMujSrePPiax.R?hvwxR*g1wLNwg1wLNbhvwxR_gWqxNBgWqxNwg1wLR*g1wLQTicxOOLicxOOnh-x(Q3h-x(Q?jHw&ObjHw&O#gpuiO#gOw)O#e-uqQ~gpuiQ~gOw)Q~e-uqRIh.nUNWh.nUO9dqu<Qhdqu<PPeln2RIh.nUNWh.nUO9dqu<Qhdqu<O@eKt(O@du"
            + "u3O@g/uQQaeKt(Qaduu3Qag/uQK{u1htOXn$nOKqm)kuNLnmijL:lJo,Meior$M]iGq<LnjVo5K{mij4M+hPhkHAlE`JU&u1htQHn$nOU0m)kuRTnmijTglJo,S<ior$SDiGq<T3jVo5U&mij4SvhPhkX`lE`JPPr}WLP1q0g7NWmtbxPpq0g7RImtbxPPr1OeP1oPa*"
            + "NWl8[lPpoPa*RIl8[lPPqzJuP1m9XvNWk$S~Ppm9XvRIk$S~L}fjboO9d_YdJed_YdL}a<g.N[]_dYKB]_dYL}[Sm^M}Y6leK}Y6leL}ZxqgN>XgolK`XgolMJe<I:P'gB>VJogB>VMJZt?WOD`c;|KQ`c;|MJY,5mNJ[Q4TLK[Q4TMJTD0eNhV6.'L.V6.'T$fvbkV<"
            + "dSYgQhdSYgT$atg~U_^]d~RE^]d~T$YUliU$W{jqS$W{jqT$WDp,UAUvm#RcUvm#SVeEI;V2g:>UPzg:>USVZN?zUO`J<UQ]`J<USVY~5vTU]J4cRV]J4cSVTi1HTsVN.VR9VN.VPPk)DKRIf~D?NWf~D?PPld:wSaf[;[M@f[;[PPjk26R~e-2GN#e-2GPPgt&QPPmU"
            + "@gTCjG@GS7di?kMjdi?kL^jG@GPPl`LGTXi;L,S7dRKdMjdRKdLHi;L,PPm#W6V[hcVzTC^QV@L^^QV@JEhcVzPPo,^nW>j-_*SK^V_cMU^V_cIcj-_*PPpXk,Uom^jrSvfrj<M+frj<K2m^jrPPnboQTXk~o+SVggnJMJggnJLHk~o+PPkBr~S,j8rgR_g9r(NBg9r("
            + "Muj8rgPPiWx3R?hlx#R*g%wYNwg%wYNbhlx#R_g9r(NBg9r(Nwg%wYR*g%wYQTiZxSOLiZxSOnh$x2Q3h$x2Q?j;w(Obj;w(O#g_utO#gCw5O#dyv)Q~g_utQ~gCw5Q~dyv)RIganaNWganaO9d8u?Qhd8u?PPeBn8RIganaNWganaO9d8u?Qhd8u?O@drt,O@d<u6O@"
            + "fQuYQadrt,Qad<u6QafQuYK{tOhROXmUnFKqlRknNLn3i^L:l#o(MeiPr(M]i'qBLnj/o7K{m/j,M+gphuH_kG`GU&tOhRQHmUnFU0lRknRTn3i^Tgl#o(S<iPr(SDi'qBT3j/o7U&m/j,SvgphuXBkG`GPPqNW5P1pIg$NWm#bpPppIg$RIm#bpPPp0OSP1nU`yNWk/"
            + "[iPpnU`yRIk/[iPPr/KoP1l^YLNWjvTCPpl^YLRIjvTCL}e>bgO9d4YIJed4YIL}]*dZN[Z5`YKBZ5`YL}T1g/M}Rqe$K}Rqe$L}R(jBN>P^g6K`P^g6MJf6I>P'gu>UJogu>UMJZv@VOD`l=*KQ`l=*MJZ`6LNJ^*53LK^*53MJU$2KNhV[/NL.V[/NT$emb^V<cdYR"
            + "QhcdYRT$`:fwU_[_dBRE[_dBT$ZImEU$X.lIS$X.lIT$YlqMUAWZoPRcWZoPSVg<IDV2fw>OPzfw>OSVZAG;UO^yBLQ]^yBLSVYj<lTU[Z:kRV[Z:kSVRD=yTsRT:@R9RT:@PPkkDZRIgeD:NWgeD:PPmy;ASagn;KM@gn;KPPlr20R~g62UN#g62UPPiS&VPPn$?~TC"
            + "jp@0S7e3@HMje3@HL^jp@0PPn=L4TXjuL(S7f/KsMjf/KsLHjuL(PPnSWWV[j9W'TC`-UmL^`-UmJEj9W'PPpG_+W>kH_3SK_p_FMU_p_FIckH_3PPr'j~Uoo,jlSvh?j@M+h?j@K2o,jlPPp6oJTXmRo(SVi:nLMJi:nLLHmRo(PPlxr|S,knrfR_hnr+NBhnr+Mukn"
            + "rfPPk8x2R?jMx#R*hbw]Nwhbw]NbjMx#R_hnr+NBhnr+Nwhbw]R*hbw]QTk<xSOLk<xSOnibx4Q3ibx4Q?kww'Obkww'O#i=uvO#i#w8O#fVv/Q~i=uvQ~i#w8Q~fVv/RIi4ncNWi4ncO9ebu>Qhebu>PPfsn8RIi4ncNWi4ncO9ebu>Qhebu>O@f@t,O@efu5O@g{u["
            + "Qaf@t,Qaefu5Qag{u[K{uvhCOXo)n@Kqm~kjNLo[iVL:mRo$Mek)r(M]jZqBLnk`o6K{nXj'M+i;hwHkld`DU&uvhCQHo)n@U0m~kjRTo[iVTgmRo$S<k)r(SDjZqBT3k`o6U&nXj'Svi;hwX6ld`DPPr#W2P1qnfvNWnBbkPpqnfvRInBbkPPpGOUP1os`rNWlF[gPp"
            + "os`rRIlF[gPPsbLFP1n$YnNWlZTZPpn$YnRIlZTZL}esbcO9f5Y>Jef5Y>L}[#_@N[]2Z'KB]2Z'L}SRZ*M}T5WbK}T5WbL}Pg[/N>Q+WSK`Q+WSMJhGISP'g`>`Jog`>`MJ[^HbOD_tC]KQ_tC]MJZ`>6NJ]A<)LK]A<)MJSA@=NhS8<`L.S8<`T$fXb`V<eRYAQheR"
            + "YAT$^<dFU_[P`ARE[P`AT$U<fcU$T%dTS$T%dTT$S.iqUAQhfaRcQhfaSViJICV2fe>nPzfe>nSVa4NEUOaVHEQ]aVHESV[&E*TU[OBFRV[OBFSVUNK0TsT.G{R9T.G{PPlkD6RIhdD;NWhdD;PPn&;CSagw;%M@gw;%PPm]2%R~g{27N#g{27PPje&@PPlN?1TCiI@$"
            + "S7c{AUMjc{AUL^iI@$PPnxKZTXkSKsS7fkL9MjfkL9LHkSKsPPouWQV[kZW%TCaMUuL^aMUuJEkZW%PPr#^nW>m$_*SKaM_cMUaM_cIcm$_*PPsOk,UopTjrSviij<M+iij<K2pTjrPPqXoQTXnuo+SVj^nJMJj^nJLHnuo+PPn9r~S,m/rgR_j0r(NBj0r(Mum/rgPP"
            + "lNx3R?kcx#R*ixwYNwixwYNbkcx#R_j0r(NBj0r(NwixwYR*ixwYQTlQxSOLlQxSOnjwx2Q3jwx2Q?m2w(Obm2w(O#jUutO#j:w5O#gpv)Q~jUutQ~j:w5Q~gpv)RIjWnaNWjWnaO9g.u?Qhg.u?PPh9n8RIjWnaNWjWnaO9g.u?Qhg.u?O@git,O@g3u6O@iHuYQagi"
            + "t,Qag3u6QaiHuYK{wEhROXpLnFKqoHknNLq*i^L:nvo(MelGr(M]kzqBLnm&o7K{p&j,M+jghuH_n>`GU&wEhRQHpLnFU0oHknRTq*i^Tgnvo(S<lGr(SDkzqBT3m&o7U&p&j,SvjghuXBn>`GPPs(WHP1s@g$NWovbpPps@g$RIovbpPPqVOkP1qL`yNWn&[iPpqL`y"
            + "RIn&[iPPtTL8P1oFYjNWmzTWPpoFYjRImzTWL}fybfO9h<YKJeh<YKL}]wZ?N[`sW%KB`sW%L}XSRgM}ZAQ%K}ZAQ%L}V=RIN>WfO?K`WfO?MJh{IdP'f%?7Jof%?7MJaAO3ODa;I2KQa;I2MJZKF@NJZeC[LKZeC[MJU-LaNhSbIUL.SbIUT$gJbjV<gnYGQhgnYGT$"
            + "]W_8U_^nY}RE^nY}T$U3YnU$UwWJS$UwWJT$RHZnUARmW7RcRmW7SViDIWV2e`?APze`?ASVd_P2UOb6JaQ]b6JaSVZ,KfTUYII+RVYII+SVU:RmTsSXOvR9SXOvPPl2C]RIh3DNNWh3DNPPkd;ESaeX;#M@eX;#PPkC29R~eb1zN#eb1zPPiO&BPPl6>wTCiB@;S7d6"
            + "BbMjd6BbL^iB@;PPpMK+TXm/KiS7hMLcMjhMLcLHm/KiPPr]W(V[n@VvTCd-VUL^d-VUJEn@VvPPu;^+W>p@^lSKds`GMUds`GIcp@^lPPvEk@UosLj|Svlcj/M+lcj/K2sLj|PPt@o`TXq^o/SVmHn@MJmHn@LHq^o/PPpqs$S,ohreR_llqxNBllqxMuohrePPnux."
            + "R?n.wxR*lDwLNwlDwLNbn.wxR_llqxNBllqxNwlDwLR*lDwLQTnwxOOLnwxOOnmAx(Q3mAx(Q?o]w&Obo]w&O#m(uiO#ldw)O#jAuqQ~m(uiQ~ldw)Q~jAuqRImBnUNWmBnUO9j(u<Qhj(u<PPk#n2RImBnUNWmBnUO9j(u<Qhj(u<O@j`t(O@j-u3O@lBuQQaj`t(Qa"
            + "j-u3QalBuQK{zDhtOXs8nOKqr=kuNLt%ijL:q_o,Meo&r$M]n[q<Lnoko5K{r|j4M+mehkHAqY`JU&zDhtQHs8nOU0r=kuRTt%ijTgq_o,S<o&r$SDn[q<T3oko5U&r|j4SvmehkX`qY`JPPv?WbP1vCg7NWs+bxPpvCg7RIs+bxPPu;O}P1tea*NWqL[lPptea*RIqL"
            + "[lPPvSKOP1r=YDNWpMT=Ppr=YDRIpMT=L}jBbxO9kJYZJekJYZL}`R[+N[cxX:KBcxX:L}^{QoM}aDQ5K}aDQ5L}^,PDN>`=NJK``=NJMJi~J*P'f;?qJof;?qMJeMP`ODblK<KQblK<MJZ_LyNJYtJALKYtJAMJUdS~NhT'Q*L.T'Q*T$j6bvV<kVY[QhkVY[T$a5ZI"
            + "U_d4W1REd4W1T$[uRmU$^eQ,S$^eQ,T$YaRMUA[/ODRc[/ODSViuJ-V2fB?nPzfB?nSVe'PCUOb1K+Q]b1K+SVYxM{TUY+KDRVY+KDSVTBTWTsRpQQR9RpQQPPl[CERIhoDvNWhoDvPPje;eSadY;fM@dY;fPPii3#R~d125N#d125PPh{&}PPng?*TCkt@LS7fiBvMj"
            + "fiBvL^kt@LPPs=JyTXo~KkS7kEL{MjkEL{LHo~KkPPv=VOV[q~VhTCgmWEL^gmWEJEq~VhPPyL]AW>tY^LSKi@a'MUi@a'IctY^LPPz8kNUow@k$SvpZiyM+pZiyK2w@k$PPx$ofTXuDo-SVq2n/MJq2n/LHuDo-PPtIr{S,sBr]R_pHqfNBpHqfMusBr]PPr<w~R?qR"
            + "wiR*okw7Nwokw7NbqRwiR_pHqfNBpHqfNwokw7R*okw7QTr=xCOLr=xCOnpfwsQ3pfwsQ?s(vxObs(vxO#pTuVO#p/vrO#mmuUQ~pTuVQ~p/vrQ~mmuURIq+nENWq+nEO9m|u3Qhm|u3PPngn'RIq+nENWq+nEO9m|u3Qhm|u3O@nTsyO@n%u*O@p;uCQanTsyQan%u*"
            + "Qap;uCK{~?i4OXv}nRKqv.kuNLwzipL:uEo)Mer`quM]r:q/LnsPo,K{vtj7M+qah[H$ur`IU&~?i4QHv}nRU0v.kuRTwzipTguEo)S<r`quSDr:q/T3sPo,U&vtj7Svqah[X}ur`IPP{*WlP1zDgDNWw:b{PpzDgDRIw:b{PPzUP%P1xya3NWup[jPpxya3RIup[jPP"
            + "y^JYP1v3XmNWssSyPpv3XmRIssSyL}oJc+O9nyYdJenyYdL}dAbAN[g:_$KBg:_$L}e8VpM}gXWaK}gXWaL}f}UIN>hpUCK`hpUCMJlKJBP'i#@$Joi#@$MJg=PLODdTK-KQdTK-MJ]8MpNJ[MK7LK[MK7MJVPT=NhU&Q3L.U&Q3T$n^c(V<ocYgQhocYgT$df[CU_h/"
            + "XSREh/XST$cAR$U$ejQMS$ejQMT$bYPQUAdmN`RcdmN`SVkoJQV2iW?rPziW?rSVcONEUObQHKQ]bQHKSVYQIBTUYSF[RVYSF[SVR@MTTsQTJ'R9QTJ'PPo2CJRIkME2NWkME2PPlq;hSafh<DM@fh<DPPk$3QR~eK2PN#eK2PPPj`'LPPp7?FTCm4@>S7ghAxMjghAx"
            + "L^m4@>PPsKK0TXp-KpS7kLLmMjkLLmLHp-KpPPvJV/V[r0V`TCh%WvL^h%WvJEr0V`PPyn]$W>u#^>SKioa>MUioa>Icu#^>PPzNkRUowWk$SvpsioM+psioK2wWk$PPx4ogTXuUo*SVqEn&MJqEn&LHuUo*PPtUrwS,sNrVR_pVq[NBpVq[MusNrVPPrAwwR?qWwaR*"
            + "oqw-Nwoqw-NbqWwaR_pVq[NBpVq[Nwoqw-R*oqw-QTrAx<OLrAx<OnpkwjQ3pkwjQ?s.vrObs.vrO#p]uLO#p5vhO#mvuGQ~p]uLQ~p5vhQ~mvuGRIq=n<NWq=n<O9n9u-Qhn9u-PPnym|RIq=n<NWq=n<O9n9u-Qhn9u-O@nlssO@n=u$O@pTu;QanlssQan=u$QapT"
            + "u;K{~Yi>OXw2nRKqvDksNLx6iqL:uVo'MermqnM]rIq(Lnsbo'K{w/j6M+q{hSGtv<`GU&~Yi>QHw2nRU0vDksRTx6iqTguVo'S<rmqnSDrIq(T3sbo'U&w/j6Svq{hSY-v<`GPP|:WjP1zagHNWw]b{PpzagHRIw]b{PP|#P#P1yAa5NWv>[hPpyAa5RIv>[hPPyeJ("
            + "P1vMXJNWsqSePpvMXJRIsqSeL}pYc%O9n`YqJen`YqL}heghN[hqc@KBhqc@L}b$_pM}d9^eK}d9^eL}a8^#N>cM[6K`cM[6MJlFJ2P'jF?MJojF?MMJcQMHODbwGJKQbwGJMJYoGwNJZ%E5LKZ%E5MJRKKYNhQnH(L.QnH(T$otc.V<oBYhQhoBYhT$dobYU_gd_8RE"
            + "gd_8T$e_W*U$h#WwS$h#WwT$gHU`UAi;UZRci;UZSVkBJ;V2kB?EPzkB?ESV`1GGUObSAtQ]bSAtSVYN?'TUZx<hRVZx<hSVQ{>.TsR`:ZR9R`:ZPPp$CZRIl1D|NWl1D|PPnI;1SahF<5M@hF<5PPk}31R~fD2BN#fD2BPPk3'.PPnL?{TCk=@2S7e]@TMje]@TL^k="
            + "@2PPoWKYTXl4KuS7gKL@MjgKL@LHl4KuPPqjV5V[mOVaTCcBWmL^cBWmJEmOVaPPt}]AW>p-^LSKdpa'MUdpa'Icp-^LPPuikNUorqk$Svl/iyM+l/iyK2rqk$PPsTofTXpuo-SVlcn/MJlcn/LHpuo-PPozr{S,nrr]R_kyqfNBkyqfMunrr]PPmmw~R?m'wiR*k?w7"
            + "Nwk?w7Nbm'wiR_kyqfNBkyqfNwk?w7R*k?w7QTmmxCOLmmxCOnl9wsQ3l9wsQ?nXvxObnXvxO#l(uVO#k`vrO#iAuUQ~l(uVQ~k`vrQ~iAuURIl[nENWl[nEO9iPu3QhiPu3PPj;n'RIl[nENWl[nEO9iPu3QhiPu3O@j)syO@iTu*O@kluCQaj)syQaiTu*QakluCK{"
            + "ypi4OXrPnRKqq_kuNLsMipL:puo)Men3quM]mkq/Lno%o,K{rGj7M+m5h[H$qF`IU&ypi4QHrPnRU0q_kuRTsMipTgpuo)S<n3quSDmkq/T3o%o,U&rGj7Svm5h[X}qF`IPPwyWaP1uugDNWrkb{PpuugDRIrkb{PPwWOwP1tMa3NWqC[jPptMa3RIqC[jPPuWJ1P1qm"
            + "XNNWo6SgPpqmXNRIo6SgL}kxbwO9iTYsJeiTYsL}fsh1N[cbe+KBcbe+L}_>l`M}]mj`K}]mj`L}[}osN>Z^lbK`Z^lbMJhII`P'hh>kJohh>kMJ]7EaOD`(@EKQ`(@EMJW.<}NJXj:nLKXj:nMJOr;=NhPk7rL.Pk7rT$kdb}V<ihYnQhihYnT$c|glU_c|cEREc|cE"
            + "T$[{`5U$_/^|S$_/^|T$[#^IUA^5[QRc^5[QSVgXIWV2iR>rPziR>rSV]z@?UOb]<TQ]b]<TSVZu6XTU^:58RV^:58SVUu1dTsWb.{R9Wb.{PPmDC{RIi@DUNWi@DUPPmF:aSagD;iM@gD;iPPjw2OR~e:23N#e:23PPi)&W",
            ",)$$),)##),*$$*,*$$*,+&&+,,((,,+((+,*((*----------++,++,))**&----++,++,,)'&,,,,+),,)'&,,,,+),,,),),,),),,),)&%%'&&)((,++&%%&%%('',++&%%'&&)((,++&%%&%%('',++*''+((,)),",
            "PPPUPVPQPQPVPWPRPRPWPXPSPTPSPXPYPPPTPYPUPUPZP[PVPVP[P]PWPWP]P^PXPYPXP^P_PUPYP_PZPZP`PaP[P[PaPbP]P]PbPcP^P_P^PcPdPZP_PdP`P`PePfPaPaPfPgPbPbPgPhPcPdPcPhPiP`PdPiPePePjPkPfPfPkPlPgPgPlPmPhPiPhPmPnPePiPnPj"
            + "PjPoPpPkPkPpPqPlPlPqPrPmPnPmPrPsPjPnPsPoPoPtPuPpPpPuPvPqPyP|P{PzPsPrPwPxPoPsPxPtPQPRPSPTPQPTPPPPPuPxPwPvPuPtPxPxP}P~Q#Q$P}Q%Q&P~Q'Q(Q)Q)Q*Q+Q,Q,Q2Q3Q4Q5Q-Q0Q1Q1Q.Q1Q/Q/Q1Q0Q/Q/Q6Q7Q8Q8Q9Q:Q;Q;Q=Q>Q<Q<"
            + "Q>Q?Q<Q<Q@QCQBQAQDQEQFQFQHQIQGQGQIQJQGQGQKQLQMQNQOQPQQQQQSQTQRQRQUQVQRQRQXQYQWQWQZQ[QWQWQ^Q_Q]Q]Q`QaQ]Q]QbQeQfQcQcQfQgQdQbQdQgQeQeQhQiQfQfQiQjQgQeQgQjQhQhQkQlQiQiQlQmQjQhQjQmQkQnQqQrQoQoQrQsQpQnQpQsQq"
            + "QqQtQuQrQrQuQvQsQqQsQvQtQtQwQxQuQuQxQyQvQtQvQyQwQzQ}Q~Q{Q{Q~R#Q|QzQ|R#Q}Q}R$R%Q~Q~R%R&R#Q}R#R&R$R$R'R(R%R%R(R)R&R$R&R)R'R*R-R.R+R+R.R/R,R*R,R/R-R-R0R1R.R.R1R2R/R-R/R2R0R0R3R4R1R1R4R5R2R0R2R5R3R6R7R:R9"
            + "R7R8R;R:R6R9R;R8R9R:R=R<R:R;R>R=R9R<R>R;R<R=R?R?R=R>R?R?R>R<R?R?",
            "W9P_W9S^Z8S^Z8P_ZTP_ZTS^^SS^^SP_ZTP_ZTS^^SS^^SP_ZTP_^SP_^SS^ZTS^W9P_Z8P_Z8S^W9S^W9P_W9S^Z8S^Z8P_W9SzW9VyZ8VyZ8SzZTP_ZTS^^SS^^SP_W9SzZ8SzZ8VyW9VyW9P_Z8P_Z8S^W9S^W9P_W9S^Z8S^Z8P_W9SzW9VyZ8VyZ8SzZTP_ZTS^"
            + "^SS^^SP_W9SzZ8SzZ8VyW9VyW9P_Z8P_Z8S^W9S^W9P_W9S^Z8S^Z8P_ZTP_ZTS^^SS^^SP_ZTP_ZTS^^SS^^SP_ZTP_^SP_^SS^ZTS^W9P_Z8P_Z8S^W9S^ZTSzZTVy^SVy^SSzZTSzZTVy^SVy^SSzZTSzZTVy^SVy^SSzZTSz^SSz^SVyZTVyZTSz^SSz^SVyZTVy"
            + "ZTSzZTVy^SVy^SSzZTSzZTVy^SVy^SSzZTSzZTVy^SVy^SSzZTSz^SSz^SVyZTVyZTSz^SSz^SVyZTVyZTSzZTVy^SVy^SSzZTSzZTVy^SVy^SSzZTSzZTVy^SVy^SSzZTSz^SSz^SVyZTVyZTSz^SSz^SVyZTVyZTP_ZTS^^SS^^SP_W9P_Z8P_XgS^XgS^ZTSz^SSz"
            + "^SVyZTVyZTSz]&Vy^SSz^SSzW9W9Z8W9Z8Z8W9Z8W9W9W9Z8Z8Z8Z8W9W9[KZ8[KXg]AXg]AW9[KZ8[KXg]AXg]AW9W9Z8W9Z8Z8W9Z8ZTSz]&Vy^SSz^SSzZTSz^SSz]&Vy]&VyZTP_]&S^^SP_^SP_W9[KZ8[KXg]AXg]AW9[KZ8[KXg]AXg]AZTSz^SSz]&Vy]&Vy"
            + "W9SzZ8SzXgVyXgVyW9]AW9^8Z8^8Z8]AZTW9^SW9]&Z8]&Z8ZTSz^SSz]&Vy]&VyW9SzZ8SzXgVyXgVyW9]AZ8]AZ8^8W9^8ZTW9^SW9]&Z8]&Z8ZTW9^SW9]&Z8]&Z8ZTW9^SW9]&Z8]&Z8ZTW9^SW9]&Z8]&Z8ZTW9^SW9]&Z8]&Z8ZTW9^SW9]&Z8]&Z8ZTW9^SW9"
            + "]&Z8]&Z8W9W9W9X9Z8X9Z8W9ZTP_ZTQ_^SQ_^SP_W9W9Z8W9Z8X9W9X9W9X9W9Y8Z8Y8Z8X9ZTQ_ZTR^^SR^^SQ_W9X9Z8X9Z8Y8W9Y8W9Y8W9Z8Z8Z8Z8Y8ZTR^ZTS^^SS^^SR^W9Y8Z8Y8Z8Z8W9Z8W9W9W9X9Z8X9Z8W9ZTP_ZTQ_^SQ_^SP_W9W9Z8W9Z8X9W9X9"
            + "W9X9W9Y8Z8Y8Z8X9ZTQ_ZTR^^SR^^SQ_W9X9Z8X9Z8Y8W9Y8W9Y8W9Z8Z8Z8Z8Y8ZTR^ZTS^^SS^^SR^W9Y8Z8Y8Z8Z8W9Z8W9W9W9X9Z8X9Z8W9ZTP_ZTQ_^SQ_^SP_W9W9Z8W9Z8X9W9X9W9X9W9Y8Z8Y8Z8X9ZTQ_ZTR^^SR^^SQ_W9X9Z8X9Z8Y8W9Y8W9Y8W9Z8"
            + "Z8Z8Z8Y8ZTR^ZTS^^SS^^SR^W9Y8Z8Y8Z8Z8W9Z8W9W9W9X9Z8X9Z8W9ZTP_ZTQ_^SQ_^SP_W9W9Z8W9Z8X9W9X9W9X9W9Y8Z8Y8Z8X9ZTQ_ZTR^^SR^^SQ_W9X9Z8X9Z8Y8W9Y8W9Y8W9Z8Z8Z8Z8Y8ZTR^ZTS^^SS^^SR^W9Y8Z8Y8Z8Z8W9Z8ZTW9^SW9^SX9ZTX9"
            + "ZTW9^SW9^SX9ZTX9ZTW9ZTX9^SX9^SW9ZTX9^SX9^SY8ZTY8ZTX9^SX9^SY8ZTY8ZTX9ZTY8^SY8^SX9ZTY6^SY6]&Z8]&Z8ZTY6^SY6]&Z8]&Z8ZTY6^SY6]&Z8]&Z8",
            "#$$$##%$%##%$%##$$$#&&&&&&&&&&&&&&&$#&&''99'&&$9965)865)8888888'$''$''$''$''$''$''$''$''$''$''$''$'(((((((((");
    static final Shape CANINE = new Shape(
            "PPO3[d['OWOEQiOKE=EzO?Q(PPQU]D^bQzMrR*QnA~C?QbOpPPTeYMZ:U-N0QaT}DuFgTqOcPPXH_BW+XmW+Q=XaQ1IvXTX*PP[?iDSl[deYPu[WbQM5[Kf-PP^bu,",
            ",*)*)'&'&$#$(&%&+)(),",
            "PPPQPUPTPQPRPVPUPRPSPWPVPSPPPTPWPTPUPYPXPUPVPZPYPVPWP[PZPWPTPXP[PXPYP^P]PYPZP_P^PZP[P`P_P[PXP]P`P]P^PbPaP^P_PcPbP_P`PdPcP`P]PaPdPaPbPePePbPcPePePcPdPePePdPaPePe",
            "P_^SR0^SR0]9P_]9R0^SS^^SS^]9R0]9P_^SR0^SR0]9P_]9R0^SS^^SS^]9R0]9P_]9R0]9R0Y1P_Y1R0]9S^]9S^Y1R0Y1P_]9R0]9R0Y1P_Y1R0]9S^]9S^Y1R0Y1P_Y1R0Y1R0UTP_UTR0Y1S^Y1S^UTR0UTP_Y1R0Y1R0UTP_UTR0Y1S^Y1S^UTR0UTP_UTR0UT"
            + "R0ReP_ReR0UTS^UTS^ReR0ReP_UTR0UTR0ReP_ReR0UTS^UTS^ReR0ReP_ReR0ReQGP_QGP_R0ReS^ReRuP_RuP_P_ReR0ReQGP_QGP_R0ReS^ReRuP_RuP_",
            "++++++++++++++++++++");
    static final Shape MOLAR = new Shape(
            "PPNw['[dO?OKQpO3EzE=O'Q%PPR*[W_BRNNRR1RBCpB_R6P>PPVVY)Y5V{PDQTVoI9GlVcQUPPZRY~TLZwU^P|ZkR*LTZ_V8PP^b^%",
            ",*)*)'&''%$%*('(,",
            "PPPQPUPTPQPRPVPUPRPSPWPVPSPPPTPWPTPUPYPXPUPVPZPYPVPWP[PZPWPTPXP[PXPYP^P]PYPZP_P^PZP[P`P_P[PXP]P`P]P^PaPaP^P_PaPaP_P`PaPaP`P]PaPa",
            "Sz^SUK^SUK[fSz[fUK^SVy^SVy[fUK[fSz^SUK^SUK[fSz[fUK^SVy^SVy[fUK[fSz[fUK[fUKWBSzWBUK[fVy[fVyWBUKWBSz[fUK[fUKWBSzWBUK[fVy[fVyWBUKWBSzWBUKWBUKSOSzSOUKWBVyWBVySOUKSOSzWBUKWBUKSOSzSOUKWBVyWBVySOUKSOSzSOUKSO"
            + "TcP_TcP_UKSOVySOV4P_V4P_SzSOUKSOTcP_TcP_UKSOVySOV4P_V4P_",
            ",,,,,,,,,,,,,,,,");
    static final Shape GUM = new Shape(
            "K7O3T}K7O|RZK7OdO3K7O3LTNkO3^zNkXaWtNkT}G;NkO3AfQzO3`#QzTeY5QzX0H@QzO3CWU9O3SxU9OdQ=U9O|N_U9O3Kh",
            "&+*$&+*$&+*$&+*$",
            "PPPTPUPQPQPUPVPRPRPVPWPSPTPXPYPUPUPYPZPVPVPZP[PWPXP]P^PYPYP^P_PZPZP_P`P[",
            "ZTZT[TZT[T[TZT[TZT[T[T[T[T]SZT]SZT]S[T]S[T^SZT^S[TZT]SZT]S[T[T[T[T[T]S[T]S]S[T]S[T]S]S]S]S^S[T^S]SZT^SZT^S[T]S[T]S[T^S[T^S]S]S]S]S]S^S]S^S^S]S^S",
            "*********");
    /** The light in his chest at the same 8 moments. */
    static final float[] CORE = numbers("PPf0YWPPeSYKPPf~YFPPhJYKPPkCYWPPo<YbPPoUYePPjmYb");

    private WhiteHuntModels() {}
}
