package com.newuniverse.nusmp.vfx.client.follower.magic;

/** The solid things of the Runebound Scholar's attacks. Written by docs/owner/art/follower_rework/runebound_scholar/kit/models.py (Blender), do not change by hand. {@link Props#thing} draws them. */
final class RuneboundModels {
    private RuneboundModels() {}

    static final Props.Model QUILL = Props.read(156, 1,
            "H4sIAAAAAAAC/4WZC4xU1R3Gz+zMusvA7EILChZ1SQmPoklNjTWtJJJYonFbTWmNaYymSy2m0ao1tmkoBdrSmiYkBEgjEbe2kdTokJR0eYRnUkizIK+yLstTUNaGsOju8hjYdXdOv+//3Ts7c+4ELrknN+T7zfc/37n/c+fOOoejBv+cS7lnU1vcN3Gxxf280TUWGrI8MbqG7Bd2XL9+fcmSJS7li6YXa3r/N7"
            + "KNBfxzPMVCPzQ0BGRgYECU92Kl5+j3hl6+7JCLL0as6enoV1bx0mEVsi7QxkrP2SW9NC8gAEWVWNMrk9ArrJAJROkdz7zuFjmHcTD0kktMKYGINb2fTjb0UoDllN8bpWd6jv73N8uQCUSs6enobwm9KiuMElB6pufskl4KsJzCvMSaXpncLEMmEKW3/pYt7ifOYWwPvQYHB2GH26lQKCCN6SNpS+/nka3ide3a"
            + "NSC6Dy2BKD3Tc/RrQ69isQgwppRAxJqejv6B0AvlAYwrjBJQeqbn7JJelRVGOYg1vTKpnuFIhUwgSu93de+6x5zD+JfQ69KlS5999tkSO5DGvJG0pfe/JRt6Xbx4sbe3t5zya6P0TM/Rbwy9+vr6yiglELGmp6P/WeiFCsup9SNpS8/ZJb0wqcuXL5dTmJdY0yuT0AtGsCtRE90Tfrs/b+OxzD/9eDeDYw7UmC"
            + "zPhmyulLx2D+wZD1Pjt9u4p/YJ3+Qe5Fidiu55Rxf3MB0xwsVdpKO7SIIkCZIlL1HbqaEjRri4s3R0Z0NKdy+O4eFhVHh/3VNuqVuK8f7UBOTwqnu17t3UhAaXRnU8a7INria7Y8cO5IAksXBY5X1GiTW9X86xsZAukCTRWKjJbtmyZcOGDbhDLly4AGoxXcRKX+yhY+gFI9jBq6enR5TfJ1Z6jn55FS8coGCn"
            + "Cv1isdLTsdgTem3atAl2MAKIVb7fKLGm5+yKPaEXJrVx48bz58+bF9Pz+8RKzyT98urzwn1l81LmYqVX/qFXmx2lCi1tKVMT6h/hetU/klyvyl1UaYuV3i/nGHpVUkpbrPTFHjre2EtpxytFPcfkeiUrLPbELPV0TK5X8HSwtMVKz9kl16uSUtpipWeSyfVKUsxcK0W98r+xl9KOVuqt+jfcHDcH41uh15UrV9"
            + "BZH3/8cVdXF9MgJVZ6v4tj6IVtrb+//+jRo0YpbbHS+/l0DL2AwKuzs/PkyZOilDlY03P0u0IvULA7fvz4iRMnVCHXy1bK9HT080Ovy3acPn36o48+UhrxSknP2fn5oRfSAIV5mZfSFis9k/S7qswLFKLo7u4WpR4Ba3rlXyVD2MHo2LFjfBLVv+zec6sw/tCtz7bzCYixPefq4MMzk825TPa/dsS7qH/R9GJN"
            + "7+eRzRXqCiRJ5ApGHTx4cNgOUf59sdJz9GtDrwMHDhw+fDim6OKfjFjT09E/EHrt27cPYNEOQKuoFys9Z5f0ElXyUg5iTa9MQi8gmBoQr+/WTCBKb1WuiclgfC/0kkv0hHVKIGJN718kG3rJpZzi9w1Lz/Qc/ftVvMooJRCxpqejfzL00vqWqPUjaUvP2SW9+C5TLJZT/L5hrOmVSRWvcmr2mMNutVuNcbYbgH"
            + "6BW4BxoMGl4MPT4Z53WfTI/v37deejK3cbJdb0fg3HxkKqQJJEY8Fljxw5gvZXb4J6gS5ipfd1dAy99uzZA7tLdojyuyPW9Bz9mipeOLDh2POLLv6FiDU9HX1d6AWkvb29zw505WyjxJqes/N1odehQ4fQXzBCIKBW00Ws9EzSrwm9ECC2NX3fE4XMxZpe+YdeCLCjowPU559/DsrSjlZqIJe39con1yt46lna"
            + "EWt6/E8+uV4BpbTXROubt/XKJ9crSSHteKXyGpPrlazQ15XYvK1XPrlewVPP0o5Y03N2yfUKKKW9IFrfvK1XPrleScoy10rlNSbXK1Fh3taLK/V0w1g3zU3D+HTodc2OU6dO2dNBaUes6f0JjqGXKDzyAFryeVsvrpTp/Tt0DL3wsoa37FN2iFLmYE3P0Z8IvfCWBwrlnT17VhXaepE1PR1xFXiBunr1KirEo1"
            + "lpxCslPWfn36k+rzNnzphXlLZWyvRMEnzVecEIoCj1CFjTK//Q66od+IpilN+Qu+Aed4/n/ofxR+PednP9wXHr3NyaZQ0tePrzzOI6i29QiKJ094LyG8RKz9FvrVnWeC+e/jgbDoE6hOnAqPSuBxdRGE1PR6MK+s7Q2IrrVnxnAIUHxNDQkChV6DdIrzpDry479C6ACq0qKd3rE57CztMw4cdudtphTsvszKYT"
            + "v9uoqog1PUe/O+3gQz/4gDq0pOxAhVZVNCPT09Gogs0Nc8J1K2Y0ODiIke+wqag2zcj0qjP02rZtW7mXqtKMjk8a5+5zv5h0h7svvbChhXPjnHAdzUuv56Lw+WJNz9HvTy9svJd+9AEVzktViTU9HY0qcG6cE65bk5QqBGV61XkTL1VlytR3J3/gZrnrk7vcLHyfbLG5YU5p/WIWUPh8sabn6DvTBfjQDz6gQi"
            + "9VJdb0dDSqYHPDnHDdmqRUod8vveq8iZdVJWWqu2mZm5L6e9NKNyXsryTlOyPW9Bz9mfCer6RUVTQj09PRqIr+SlKqEJTpVedNvFSVlH+d+pCbWPPS1MfcxLC/khQ+XwmYnqM/f+P+iqpSAqano1EV/ZWkVCEo06vOG3tFVUm5aPqQa0w/OyODMegv6aPfiFJRVUpAeoy+/8b3fFSVEpAejkZV76+VK1eKUoWg"
            + "pFedN/Qqrh33EL4npxsfdM3u9i992zUPfW/8Kr821T/6ssvZ+Sau39SPNniK6Y0Det8mVnqyvo0ESRIklQMO7thuxAtKc9T/pAqj8fzhWY+nWD3fiX5qBy6cG375yydB3TquCxXOGd/pmr/YfNs9VuFSePCcieuZEOv1QRVC79vESk/WKlxKkgRJ6eP3yuF7bn0Nym+NfwVev77tZXj9Z1K7eY2FGmd2c6o/ux"
            + "lPIrw7lLygh5ex0pM1r7EkSZAs/RJob4jDP5g0FsqXbhsDr3/fPhrJz508n17ZVqh5zsX13E8++QRGYuEFPbyMlZ4svbKtJEmQrPzVcbj9K+9DuWnSP1xzavLkda55+K47h83rbqhxjvow1T/qw08//bTcC3p4GRvpwZrX3SRJkKzMsPibO78DZW7yHHj96a6HsMpzp7xBr1FboebZguuW7u5u3BXxb7DU444y"
            + "NtKDpdeorSRJkKz08s83nYXyl3eecs01mSknXbP/19RvmNejUOOs70v11/edO3eu3At63yZWerLm9ShJEiRLiN297o9fXYhP7pvyK3itnPoaZvf9aQfoVd8FNc/FuF6Mb0T604O8oMcnizU9WXrVd5EkQRIWej03r9TeaROgXDh1nGtOf336WDiem/m8eT0HNc8crnP4jodvevF9SL1vi1jTkzWv50iSIInyND"
            + "X+rc2pE1Md7MTMH+Jexj0Z9DJe1vAtpZRhR1kvW++LDfcNrVSpU0wvduQT4IXu5y7A7ucugN7/wA5cqJeRw1L2cu3rcS9bhRW9DIsVK1bE94b02gfU+2LDfaO0aZR62TVnvsZeru2Ne9m8KnoZ4p07d8aU9NoH1Ptiw32j8u8O6v3MK+zl2oG4l+lV2csQ4/W85PVKvG/Ay3pfbLhvBF7W+5lF7OXaXXEvm1fY"
            + "y+Vei+J9A6tmvR+xwb5R6aXezzzDXq59Iu5lelX2MsRHjx4teT0T7xvwst6P2GDfCLys9zN3sJczm+JeNq+KXoa4o6Oj5HVHvG/4NvW+2HDfqLx71fvp3ezlTG3cy/Sq7GW8smFeeFbqPtwd7xvwst4XG+4b2DGG7LCnQ9T7Lezl9J/jXjavil7GyxraZN26db29vfBqifcN36beFxvuG6jtih38e6Wr8dPybk"
            + "Zm84y3naudMes8PqdpRjt/tKvsytIfl5Wh6cn6Y9KLDZ/m2DQAdnZ2GvV/4JHYiOggAAA=");
    static final Props.Model COVER = Props.read(54, 1,
            "H4sIAAAAAAAC/4WVP2hbVxTG731NmvjpPclKKNKgooh2Lh4KIShD1yyZgujkuZMx8VBoly4dXNvCmA4eUoU4MgQFTImxSzLF2NR/O9RVoZ2M40WU/tkEIViv5zvfu7F1pbrH3GNhvt8753z3PLkwaYyZKEhOFgqT5U+YzUSua7tRiGPCXNeEX50Lo5Es6K8JY6BHThZAgAQBMjkXxvD5VJL6z1pEztVyHbIi8p"
            + "BabE9rmdvy0yp8zFy+ZFrmtubwSvdyF8eEZoCCPqmBRS5fSmpgk1pGiHdDHBNmBjostJMHtlhoXxmzxfc+Q86PBU9sMbph7kY37J3oqb0Tf2eW+tyw+TFQzHwCKVHexQE9SKGKaaEKs6sbhe+IEziBuBGE+/v709PTy8vLOzs7xlKP5zO7Pn3qG43HGuiQ+uQB89u5PEoK7e7ubm9vN5tNdtjrYKJeB/peB7V6"
            + "HXUinQmODLoB/RnFJzg3lBK6n8KT5Y7aLrta6A5dojt0OTc3Jz6IJ9ohnp/UyFLPikMoiUca7DCpkaWe3frUwcFBvV4XRJ3nFM4T3hecvPBNSd1w7Nme/B9VWsTNFkdRhbnc1I1Sx90NDKOozI+dZee4uwHf+eKovFltl11d342ZmRnZDbEidb60iL0FRT2r+xT3cEkDVLmJDQRLPTv0qb29PVlFWV35wA5xR6"
            + "VFeFhuIuMv7m10b6f/fkFJClVcdps73A08Gbvk8ttag2+lbJQMlb6V0KMWM7Z3GMU9PHsrqS83mV23PiVLKKu4ubmp28t+nA9wj7fmf/cOd8NltycXU7l7+U9NK755/UfTil5fL9nx7Mv8NTsuHX4bX8YJqtJh9VeNvzSMpT68pflzUGRBZA1OUAV5qPGPhrHUXy2h4tXvUYWsEm9wgirInzVcrVRfijugsh/Z"
            + "cbIgxEM5QgnZ1vhDAxT04a3MF+gw+hAUWH8uduhqUR/fRI5egyLrz/W7xt8acAP63D1UzL7UKsr6c9FDR1FP/+k5WX+uXzT+1DA2vR11O2pce9+uxK9Gn9gVuWGZCcfIXKbaf8vU0+3wEFTKCpE1OKYKsqfhKOrp9kgdVcgq8QbHVEH2U9TT7ZF6dtGukAUhuyhHKCFPNc4o6Ol2eBh/AAqsP5ffIfR0O2qAIn"
            + "vxXOntqNvxK62i7MVzpbej/tNzsv5c/VQ8NTpl70eT+Ya9n3meWwqeZV7kHgXPwjC3HX6tpyKfK/KlIV8CDQ0TpHqj+QellAWRMXoqIOX/+NbW1m8aJqB+5BQVM+uokrIgvtRTAXlycnJ8fJx2GFA/cpr9SamHoicLoqunAnJ9fX1tbW1fA5TqTbykHTaUejg41+zs7Pz8vJuL+mhSqedKKevPtbGxIV+GfMvg"
            + "BvTxlFZ8oR2S9eY6Ojo6Nxf19J+ep6w3lwy1urrq5voXuZPXQmQLAAA=");
    static final Props.Model SPINE = Props.read(96, 1,
            "H4sIAAAAAAAC/4WYPU8bWRiF772zy1ojZ0IXmoj5AZHcULiktBRF26Rgq2kpo/wDWhAwQpSUkRIgQIwZ5J/gjo9tUlrgAiGtFAnJRYQnec977CWaSPN6NVOs5jnnydw5RTJZcfKb9Jzzrya9xWW5rywuy/+K/xr7OVwuxn/j8fib/h4eHmbPl5+dC43y8+JyaJAFESJcLgYpD/83+znH59EXpFWoFbIgIofLxS"
            + "ClRZ6/u7u7v793js/7t2D9WzxPVokJLheDZIsg2sXnwxt4hjfqpiyIP77jEmqi1LfZTwg+/0k7P+E9kAXx5xiXi0E+zH5KPQ71Hb4W9v3ktc/9+8ehz51rxtG42cUV4mYc4h+//JyfvFNqIFSLLHOasR8/H+NyQrkqNZD81uQd8tnCRhAgQYDc3d3d398fDoeXl5dCaX4pjWGtFDaskYLds39wiWH3N0N1K/tC"
            + "JWSZU29Y9iU/mXpqCxurht1ud2dnR/QuLi6E0nx97yPpyMOIFOwShyvEsKx2wU2pjCxz6g01P6MnW9hYNTw7Ozs8PLy+vtZ3yHy88bAmf6r/KbX7iCvEsKx2wc134EmWOfWGvgM3erKFjVXD4+PjoihETySF0vxQ4IxCgTdPCnbP/8Ylhh/Db11wC22cNVnm1BuGNs6XnmxhY9VwfX396OhI9K6uroTS/CjFO4"
            + "hS7SEFuzGuEMOy2qVuOSl9f4X9HYZc89WTLWysGh4cHGxvb4vhzc2N84/DuQ/Y1NwHbLmxhFU2luwtKzUQqkWWOVVD6dra2pLzur29xb4kX7aMfLaw0doy8ktpxJYbS1glKGvLcCv7QiVkmVM13NjYkM9eDku/qLIv+cnUU1vYaG0Z+c7JXbYsz49IWVuGm1IZWeZUDU9PT8/Pz2dflOZn9GQLG60tI9/nyPf5"
            + "E2VtGW6+A0+yzKka9nq9k5OT2Tv0HbjRky1stLaM/FDgjEKBN0/K2jLcQhtnTZY5VUN5G5ubm//qD/vC+dKTLWy0toz8KMV3HqX4eqeUsWV1y0nhzpyqoXxO0iWTZFeu+erJFjZaW06+YlPJV2x5fhWrnF+1t6zUQKgWWeZYW5Z82TLy2cJGa8vIL6URW55fxSpBWVuGW9kXKiHLHGvLkp9MPbWFjdaWke+c3G"
            + "XL8vyIlLVluCmVkWWOtWVJzujJFjZaW0a+z5Hv8yfK2jLcfAeeZJljbRlu9GQLG60tIz8UOKNQ4M2TsrYMt9DGWZNljrVlnC892cJGa8vIj1J851GKr3dKGVtWt5wU7syxtqz56skWNlpbftHEpl40seWFPaxyYc/eslIDoVpkmWNtWfJly8hnCxutLSO/lEZseWEPqwRlbRluZV+ohCxzrC1LfjL11BY2WltG"
            + "vnNyly3L8yNS1pbhplRGljnWliU5oydb2GhtGfk+R77Pnyhry3DzHXiSZY61ZbjRky1stLaM/FDgjEKBN0/K2jLcQhtnTZY51pZxvvRkCxutLSM/SvGdRym+3illbFndclK4M8fasuarJ1vYaG355Rds6uUXbFn+fi2rxN+1rS0rNRCqRZY51pYlX7aMfLawsWpY6dL8Uhqx5cVlrBKUtWW4lX2hErLMsbYs+c"
            + "nUU1vYWG/IfOfkPtJ/DxmRsrYMN6UyssyxtizJGT3ZwsZ6Q+b7HPk+f6KsLcPNd+BJljnWluFGT7awsd6Q+aHAGYUCb56UtWW4hTbOmixzrC3jfOnJFjbWGzI/SvGdR6n+exQpY8vqlpPCnTnWljVfPdnCxnrDnzOa/eJAFAAA");
    static final Props.Model CLASP = Props.read(62, 1,
            "H4sIAAAAAAAC/5VVPU/bUBR9Ng40biTWTsz+BRUDM1unVogf4Ilf0LFjJQJssGTIVCHUsRMzUhmRqJC7glQEonxGBmKT13vusVVi3Of0STnKcM499517X5ItTr81C8Eusb1iFrJFYCecSmdTfPywE/rhp2fHeODbvWyR2F6xe9Davarq5OTklx75Iqpk+o2ZA9rjIGl/Jpq52dRLOyE+JpxNTbi2traqZ3193X"
            + "hZBD7QzGUR+EB7DAWUUEBJ/sbGRrfbhRc4ZFJV7zV+L3qVHdIRWPV6qeK9BDXJTFNtUGnOzJy9sc9JvFifFepVEoXkIElKIJwXXNinprHLKY+rRCJC5s95MXlBnTXnXp/h0dHR4eEhvLAJ3Armz1lUVT/0/E1Dd6mYtU5NK7jnVUxql73pHtZ6jatGndaCF3gDYhh7wagDrKZhnx3jgW8iaIFhbCJoTVRV/dZz"
            + "ocd4/nKQmL5i118O9wvs45XgteCV4LXkeZ5lWa7HeE/b4Cv2n7bBV+xW31dWHlWxPplU1XuN34teZYd0BFa9alS8V59JMlW3ijkzc/bGPifxYn1W+KdqVB7OCy7sE3z6ulXMgZlw1py7O0NuAreC+XMWbhXrl7MGnxWqquvr6+Fw+PDwcHt7W3bIruhb7/X4+Ch7eHNzI+thvGHS+mb62T6xfWH6wwTo3nnwbQ"
            + "9aYPvC9qC1PbcqD1ofTQy0SR6EEdHE1Q6vrq7kr+H09FRfyrAHPtDEwx74QJu4d4P1yaSq3mtcRa+yQzoC3V7kkM8kmWqDSnNm5uyNfU7ixfqsMImKXZX5g0/fmt8N2aj7+3vdDeZQ5K+z5tzdGXITuBXMn7NoSJ67VMxap6YV3Cp2yK7oW+8lD0QuNRgM7u7u5N9hHmm0IiJyCOabdx5824MWCC9om3a+FSNz"
            + "oE1aMXoDNu3hVA4+0MRTOfjAlzt/fn4uj+Xy8lIeC7zAIZOqyb3KDunYvPPkFLfTJJmqW8WcmTl7Y5+TeLE+K9Sr0jSVHzdZYEHOCy7sU9OI6nb+5byYvE04a87dnSE3gVvB/DkLt4r1y1mDzwpVleytXE0GLV/KDtkVfSfx8j7MHHiB2Wm/EzQzB/4rYijc16l+Qvkebm1tbW5uftFjfPLtUpPqu56feoxP/u"
            + "irOjpUsrRnZ2dFhz75dmn6/f90WPB3mlT7esoOyS8ycXcop+zwD0qbRp8UDQAA");
    static final Props.Model INKWELL = Props.read(70, 1,
            "H4sIAAAAAAAC/4WXv04bSxjFZ9YWkRzb29zC4glQqqSLqO4bhI4mhYtIeYFUKVygKBUvkM4tUgro0gDh32q7RIDAggsIdK+hSIeySuGdud/5zmLZ69V4I4+i1fnlt3O+aO0xP4yxj/bRGPMj+mDe2bqtm3fRh7apZc0GPlGjbaKGn7iM9a9AGbKadyOscVbLQIKIszLlWrCQZT5fhzHsAuVfkWUeqxuFXbC4Fl"
            + "nmYczXwy7syLUKVvPYXb4edqE9YZRlHk26UdjFzskyz/7nuLRtJmVNdV7pvHmxbbLMy5103rzYNlnm5U46b15sezyplOu8ebHtMZvqvNJ582LbZJnH7ubNi22TZR5NzpvXuHNOKuU6b17mt/T2JnpjUvM7+mK/2b/kz7foS2yeZe0GPguN2Cw0Li8vLy4uCiryz0GRZd79Uip7loEEEWcLjX/0eqLyLVjIMp+/"
            + "h7HCJdck5Z+TZR6r+1V2TVOw5FsFq3kY8/dhF3aUb5FlHrsTatY1sS+0J4yyzKNJecKSazAYnJ+fT1LSubLMs/+wi20zGb2I/pihGUZ/ohdl19SUI7ZNlnm/qFTJNU2xbbLM52cwhl1su5iU5rH6xbCLbRes5mHMz8Iutk2WeexOqKCLbZNlHk3KEwZdReeclObZf9jFtpm0y7VPZs2s1T7Z5WrXwcHB/v6+/O"
            + "/Vtsky73tKVbqSJEnTVJrXtsky7xIYq11CHR4ekvKLZJnH6nvVrqOjI6XYNlnmYXRJtetQL7aRn5FlHrsTqtJ1oJc0r22TZR5NyhNWuqRAeUhSwijLPPuvdsnjKWU+1t7aJbtUe2s+2o3aV7NpNmtf7UbbWHnv4mPk3Wsa9/f3w+Hw5ubm+vpavs0/gyLLvF/BGmc2AwkizkzjP70Eubq6ku+UASxkmXerMJZd"
            + "/+o1SfnPZJnH6lfKLkHEJcj4Cd2gYDUPo1sNu7AjNyDLPHbnVssuqUIK4dtevvWWYCHLPJr0K2WXUHxCqZGUdK4s8+y/7Jpunm0zaTfqrzGv+uvZeeV5PhqNxr++tG2yzPsVrGWXIAKOfwNo22SZd6swll0jvSYpv/I0KeSxzs5rmmLbTyzyMM7OK9dr/G2ubZNlHrubndc0xbbJMo8mZ+c1S6FzTgp59h92sW"
            + "0m7XJ9E+/Duvyt7Cr9Wta2yTLve1jLrtJvNm2bLPMugTHsYtvFpDSPFe/DkIttF6zmYXRJ2MW2yTKP3eF9GHKxbbLMo0nfC7uKzjkpzbP/sEv+fclJsmfWsPoe7rik1Y0fWg9xt/XQ7re67c7Jycne3t7u7u7p6am00QNFlnnccUmzLxRIIZr9duf29lbeNrLe3d1J8wksZJnHHd9rduIuSBDNTru/vb0tluPj"
            + "452dnadzCs96xRlHzyzxT9ttf7cP7e+mE/80/dmTlH3kWY/nKbIgWn/jYzogq86VPOvx7EYWRPOl7TZfmj7Iaep/xjT9/MQOAAA=");
    static final Props.Model BRACE = Props.read(68, 1,
            "H4sIAAAAAAAC/4VXTWsbVxR9I0turciyhVNl0Z+QKBCowZCuuvYudFMKhey6NLQQShZdd1HvujRk13WxcYvBxGAvTMCDI2hx/f1Zf3/KI9mSZ3ruPfMk643AA3OZxTk65965975R2jd7Zjy9GW2Z8e5X5l8z0l3ynpuRXNa87s3oncVzNrp3GY94idGwsKJRcnNZ70VvRm7jg+UnWdFwGopgQYWsaBSsACy5x/"
            + "A85rAUn1af9Eauq3V2dnZxcXF7e9toNJoOldX11PvalFM/mpemnDetvPAc5xWG4X2HyiVeYlTKm5YWWH5Hh8olXhSV1cwLz628IEcWHUbDxNOnq4WkLi8vd3d3NzY2jEdXcUbPUhUvbd6mvvXS+bp5LblJTnjOUqVSqdRqNbKiErnESwwb+br3QvREBywnL7oil3hRVFYguUlOeB5j9W5ubq6ursiiQ3AVT5+u"
            + "FjLa3NxEUtvb28ajKyJThe4vvMHIzzS8wb4AOdX1zuI5C4mTk5OFhYXp6Wmywga5xEsMP/QF0BE96IDlow5BEPyhF6qhrsglXhSVFWhuyAnPYxC6vr6emppaXFwkiw6RkeLp09VaXl5eWloCpVwuG4+uiPTe93yPzv3900nvufSgzJjMlvTif3rZ3qCrOCPFSww/Sl9I30u/S39sbW2hhux8OFRXMVfxoqisQG"
            + "ZMZkt68fDwcH9/3/Y8vZFLPH26WqjG0dGR7Q26ijP659FPphoeZIum2nm+7u7umJe6Ipd4iVGP2/PHx8enp6dISjuKrsglXhSV1WG+IAQ5sugQXMXTp6sV6oVKah/SFZEN/9Gf5rvGO4nufEGiWq3W63WtBl2RS7zE6J3b8xd6URHVUFfkEi+KymqbL0wW5CAEObLoECzfssRhu9bMzMz8/PzPehkvdqVIcAOp"
            + "fO83purOF1WoSBZ+X7nES4x63J5n5c/Pz/V9xa6US7woKqttvqiCUuiOiqutXOLp09ViRrOzs3Nzc1J5cUWk9z7/iUxK/q/kfLErbPfSVcxVvMTkfGGykBEiUtPKB2TBm+JFMTlfTSFOinojl3j6dLV2dnbW1taavaGuiEwVCl/KZiv84A2688Upxjhje5Alk6IZKV5i+MHteaSDlbiysqJnCl3FXMWLorLc+Y"
            + "IchLBAyKLD8CPx9Nn5rMREY4HIZhNXRKaePX4rJ9Fnj5PnF9Y7VigWjnYUXZFLvMTk+TUxMTE5OYmljW0vm01ckUu8KCbPL9/30U5gwSRZdIiMFE+frtbfeqGG6+vrchKJKyK7nhY/ly+HJ4Om7M4XT0m7e+kq5ipeYlTqPF+2o+gqzkjxoqistvlCEfA5ZM8UeiOXePp0tVZXV5HU3t6evmW6IjLtF3+Rr74n"
            + "v5pxd74ch+qKXOIlRsNuz7vfG+KKXOJFUVlt85Vk0SFYiqdPVwsZ4azE+sWLNl53qfgVviRfFX8zI7HDmNXqw2RexEuMRmOHcTVavZHMi3hRBIsObTWafZjMi3j6jCtvq9GmhXWNhYOJxprCpPSnh7xKqsaYeeNVon6JuWxX0BfIncL3fMp9X8CHOeFKzLwJc8INcw+zqGXxVJQ+5Ptqnin392G/1bLeqCgMYQ"
            + "oj+Y+Dv08kWZ21sGQODg6wD/H9YLWsQypKdLWwDNHt2DZ4EFahJr/POKCsgaGHa1ioiTfGAVWU+DCLWhZPxc41tHvDqgiX3qj4UA0Hhqw3sjprsQ5YU7oBqGUdUlGiq4Wag4iyK+t/o+zrWVgOAAA=");
    static final Props.Model TASSEL = Props.read(63, 1,
            "H4sIAAAAAAAC/4WWPWtbSRiFX0k4BuFILl1tQEXY0kWKEFJsFwikShtwIFvuD9jChMXkJ2wZQwKq7BUYArYFKVIE42KL1C5MJC9myxT2tdYf9933nDNx5MnN1Yg71Xl4Zs7cD5nNL9tDuxfzTzaY/9N+NYt5v2OtYqGNq9nuWLO9u7s7HA7/4bCG/828WOb9Kdhu0SpAgugWzfbOzk6A05SPxSqP2V9XuAI8Oj"
            + "oaj8fWgMU/JpZ5GP1+7tIKj4+P6cKOfCxWeeyu0hXUaDQKUFTsSyzz6qTCFePaxQZSe/fmJ2xmYg9zl0+NaOPpt7aVjz0Gm7u+p/x1ao95zD6ud6mBxDIPo3+sd6UG1B7z2N1Ml3oQy7w6meG6O/e7PbNnMd+1L7eW7IW9iPlLxxrhwWXhsvZfHJPJ5OrqKto4ICWWeV/H3C0aBUgQ3cLaGxsbg8Hg4uKiLMug"
            + "+rCIVd4XYcxdgWxtbYXo/PxclB8klnnMvp67BhxXHFqh9xPLPIy+mLtihZubm1EFKewoKLHMY3e+mLvURlBcIdrzA7HKo0lfr+5wmorOxTKv/iv2FVQs7/LyMii2nU7q8NZnnF3Mh7kru3vZdmKZ9z7m3JVRalsnxbz3YJzhUttimcfs/Rkutp1Y5mH0Xr1LbSeWeezOe/Wu1LZOink06f0ZLnUulnn1P8PFtt"
            + "NJPZ7/ze7YnZgf566zs7OiKP7gwD1PSizzPsKcuwKJR/KaUts6KeZ9G8bcFUjopqloWyzzmH2Uu/7jmF6h9xLLPIy+XeGaotR2YpnH7nw7d8UDMtVGalsnxTya9FGFK8BpKjoXy7z6z10TjmvqrVnjVeOVmb1tPGi+tzVba75vPOhat+i0ccVsnfzuXQElVnl/SaqIn+ESe5MqV2ERq3y5B2O9C5SviFUes7+s"
            + "d8FSriaWeRjLvXoXdlSuilUeuwuq1oX2giGrPJqMFda6UudklVf/9S61nU5qOPezPbEnMQ+rXfEl0jeFbYtV3t+RqnTFDUxKbYtV3h/BWO9S24llHrO/q3ep7XRSzMPoj6pd5xxqo9wTqzx2F1SlKxB+9dS2WOXRZKzwR67YmihbSyzz6r/epbbTSR3O7fO/x358iTJX9BBPZfxt0N3LthPLfHzZQWWuM46g9B"
            + "9AbeukmPcejLnr5ORElP6lqG2xzGPG9+umK6PYdmKZhzG+RJkrNhVvttgUKbWdWOaxO3y/broCOT09/dpGalsnxTyajBVmrlheRkXnYplX//UuPZXpzcYnWk9o91PreedD69/Oh+ZS91PzzffvjXinrXyd4z1AFsTtX3A1l0BWvUXTm41vKrEgFpZbzxeWm29A3qT+B57shrJKDQAA");
    static final Props.Model TOWER = Props.read(22, 1,
            "H4sIAAAAAAAC/5WTsW7iQBCGx14sWZvECCmFm0udh8gDuEjhMqUfIw+R0kBD4TfASYpzk4dApECIBg6Baa7DGHtxbmZHq0QEocsvzSeK+ZjRwigfQOQiZ3ZKkSuf6MmLol1QudKTrtxut/v9fjqdzmYz6jWW8slifrc2m81qtXrXYUv5ymcaS/knZu12u/l8vlwuqddYZjd2j608z9fr9Wg0Go/HAHXYeWilrZ"
            + "R5/dhK65Boy3YhCl0xfo4POr91AEx/56EOyWJ+t/7qvOiwVYc0kWisOjw9602HN2TL7Mbu6Vlpmg6HQ2OZDdklflqetPE9+v1+HMe9Xq/b7QI4yfVjFVUREeDXPQCzXVxh/1XRhktJ9fElbDkJu+es1ZcA0BS2nOT/Z/Fu7P5sVhXxhjyRv+HEa+A7IPFBAKxMPim3CZjeQLlWRgScYxVUlxKk2bDRAaB+UZJL"
            + "9AaiJFeU5y3lyqcmIFqZcr0BswnOW6KkfmITiJL6iVZ23jpEcOPc2glRBHCHl5IRL6SHd6JL4mf5R+dZB4D6qwm51YT68SoDojakLkkmHiNa5j/v3MKNnRAPEd71ncqIIji2FosFWq86+HtNqJ9oJ3jR2E9U2fGGaOH5mw3/AZJDq4qkBAAA");
    static final Props.Model GATEHOUSE = Props.read(89, 1,
            "H4sIAAAAAAAC/42XvU8cVxTF38zYilnDYksuUqRISe2/wCVlChdbpkw6mkguRwqdQRpBYUCABBLSSizfCMUSXx0SEASIb4QgBbAICcJHliWeWXLPO7wAs887HmmvKM6Z39k78+5druuVcv2Xf7BW/+D61/Wo6dTLQm0Bn9SbdCr15k5fpVIpiiKljF6pSLuiey9c6T/xoevvRxddkdyf1biir7CIU8roQWQ2ei"
            + "uzqGQqUuhyU7UFr4BPOuWm0qnGxsbf9SV/0FVqKPzKWpMrNVzXo8ZdMzMzo6OjV1dXhUJBKeijjL5/BvooA2+UibvuHl10kWX0JMIBJxxwDg0NbW1tCUhwTEiWyUZiEgsaKumys566ih9B+TfHCn3xo60bIyMj3d3dy8vLl5eXSkEfZeBFBRHe8oR7e3sEyR90kWX0JMYT+r7f1NTU3t7e2trKhGSZbCTGWdLA"
            + "4eFhaeDNzQ1Y0FBJl521s7PDhBsbG0qFS6CUzlmhD5ds3RgcHJR34+zsLJ/PKwV9lIEXFUR4yxNOTEyMjY1JyPHxcbrIMnoS4wn7+/s/f/68tramWYYCL7ORGGfJG9Xb27u5uTk3NwcWNFTSZWetr6/LIz48PDw9PVXKeQ2K95YVeue1rRvSCsGdnJxIQ5SCPsrAiwoivOUJxSUNkVZIQ+giy+hJjCfs6emR5s"
            + "uXksfNhGSZbCTGWdJAaaM0UNoIFjRU0mVnraysSEOkFUdHR0o9fw/Kd7+xQv/8va0bHR0dcljkmCwuLioFfZSBFxVEeK1n+S996VNpKHBRT2LluWEo8DIbiXGWHC45Yi0tLXLEwIKGSrrsLBnUwpJjoid21SdQMHVRoa/69JV3Y3p6ulgs6oR6SmfgRQUR3qTJZihwUU9i5clmKPAyG4mV5wbvTyVd38LSmyiL"
            + "OY9ak3OzmMBuNnk7OAG8qDU5J4DXCeIuiSfLSOLpHhoKXNSTGE+4u7srr4e8h9J8JiTLZCMxeaeYbHTZWeU7xc1izqNCjwls7caBvrQLeieAFxVEeMsTdnZ28nstLS3RRZbRkxhP2Nzc/OidNxR4mY1Ey9aTBXF7e6s7z/tTSZedJWeErdAzCrPazWLOo0KPCVzejafzEHongBcVRHit70Yul5PZe35+ThdZRk"
            + "9iPOHk5KTMw+PjY5lvTEiWyUZinNXX1yf7a35+fnt7mzvFZKPLzpL5KQtFZqnesJjVonnLCj0mcHk3nu5K6J0AXlQQ4S1PODAwIBZphTSELrKMnsR4QrHIWjG70lDgZTYSLb8Bpqam5BHfs6Chki47S1aJNERasbq6yontZjHnUaHHBC7vxv7+Pt8o+YPbwQngRQURXuu7IctIjol+ew0FLupJrDw3DAVeZiMx"
            + "zuJvtra2Njli3CkmG112lqwSaYW8Tv/vFDerf89nMXXdLCZw0hSF3gngRQUR3vKEs7OznPNynOkiy+hJTN4pZJlsJFaeG7w/lXR9C+tLnbxVDc+2WGs/eA1f6lArdwP6MIAXtfZDGMAbBskusoyexHhC+Ukjx/8ffTEhWSYbiXHWwsKCuMyvFN6fSrrsrK6uLhn1XfoSQpuqC/3wF9aqn0Pfa0NV4nAK+KRTqu"
            + "x7Qe/58Hpa72mvl+By3qV+Cv3SLGvNj6HvvENVqRpx4FMtruqYC3rPh9fTek97vQQXOxB9z/rqAD1Erfy8oH/o4auDMIA36SkbClzUk2j5j0OGm/yLrXfK4yfFbCTGWSV9PbCgoZIuO+tpwrsXoKgiK/R3L5K7AX0YwIsKIrxJ3TAUuKgnsXI3DAVeZiMxzpKlLMvo4uJC/0/E+1NJl531NKGbfzgdz7Z0H/LJ"
            + "3bg/73lWEOFNngCGZfQkWib2o6dsKHou5U3CpG7c58mbar5d5W78B1+Ng/bGEgAA");
    static final Props.Model DRAGON = Props.read(56, 1,
            "H4sIAAAAAAAC/4WWT0gcdxTHfzOz66xjsik0hxw8CG1vPSylBw+9JOSwpLQU6mEPOYQeQy8tPeTgQcSCPaR4yRo8lLQEHGFNA2JZioKWgotgEVZ0NUKDRK34Z9dVZ/90Zrbvve+u3Uynmx/8vnh4n31vvr/3fj/drJ7wbhtJVj2lp1TOs1mvOtecKxbvuHXViVuNtqWU/iSyo3KIB2tMRx94t02iIhbvuGUSNT"
            + "Exsbi4+EKWUtod80uihEW89jS28F/q+Ph4fn6+VCoVCgWl/F+YAot4/y5rN1Exi3fc6ibK8zzXdcvl8snJiVLePc4CFvHu52EV2ra9ublJ6aRCfDtYxLviT5Ciwubm5kqylIIDiPTIk9qCbrO+wUOJ0euR32sLcAO/E8z1om0RJfHaB2aCVNwId55M2N7epiLFDcT7f4iKG2CDHjqOc3FxcXp6SkdAzku818UZ"
            + "4QbYYK6lpSWqbX19PZPJkIcSDx/gSbjzpbbVcgOUn9Tt84yWZQ33cGpqSnIhRjuOvHuegTP4nc4eIl6Vo0+IFWfAhle4t7cnFSK+EWeFM2CDHqLCv2Up1Yx/mzPCGbD/W2E+nyfnJR4+wBOwnT2EG6D8Nb1aHtDeZw33sF6vV6vVlhtNJyVe+8xYKw+EVLi1tbWxsQEPJUalI89J4aT8TkiFR0dHrQoR37gvKs"
            + "6ADXro+z48rNVq5KHE+885I5wBGzKVbafc9AFOghVPwj0sFovS83AAkaDC3XhtljXEIB7V4ks7U+7LaK7e734dzblZr9e03UHvCzNRv2c5cceyZFv0t0XXGhkyPT09OztL89Vrxmp97oC56tl+X3e/l/KTpl1LXnM0OmHeijKqf3PRxUhu/BbL+x97t2If+h+5N67Yxgg0SJHn1BitO8q/az5q3ATbiVpZWSED"
            + "WxSygH1Drp2dnUsqFX2oPnWTkULju+pqVzbyFjTYG4eHh5VK5ZLSIu+oH8F2ouhwd3d3WxSygO1EUYU0/i2qPqrbxmOod9/YUV+5PxnJxq9MMMkEk4inYSFPAtS3+jP1Cdhwim7s5eXl1ylkARtO0b19cHBAk9JPXTfmr0VGz141+rtunPdB2XV2n11n98nAoaEhTxadckYbO0s1dURfPauylrM91IM9jmyr5z"
            + "IXXRroDYq/+KapFO9cZz1fC1IVWSMjI5QRVGWsqRRfTQhbClKnsuh1Hh8fpxf2e54Ro4/nRf+BZ0R/xfMiU+LItnhafFn0ms/MzBCV4RmhSJoXLcszor3keQm6gduGpgzvcm8s7xU1nXr43PiL+xYa7F7ygSq8fM2HzUf+LthOFCpsUcgCthNFNxudb4sybkYfNn7WRyMFtWQmuG+hIT3fVqHxmLpdB9uJopag"
            + "W/fyuyQL2E4UHTGla1HRB9y3UOM96nZDv2UkVTq8e+n22N/fD1CW/qzxJ9hwivyX/23aKWQBG06Rk3QP8D3PM6JyPC8qxzMCDTpPTUufhlMjaoBnpKmDPCOsZ1XpXEu21dN+z+OFHeAZaeogzwircz1IVWVRxuHhYVCVsaZyfIm1mghSRVnpdHpyclKpfwCpu/BE0AsAAA==");
    static final Props.Model JAW = Props.read(9, 1,
            "H4sIAAAAAAAC/42PQQrCMBBFf6QQCG3duvAgOUKO5jE8Ro+QIxTcegAXZRaCHTv5LlIV64f5q//gzZw03k9usN4ddQQeV2sve2mCXR+89EGrANy7AeelJ3cAyL5TlypG2X5OpVujyHbipQ12TegW9lYFeO2LJ93I/mNISqOOU0K23qLKR4XlHhn5k1r/RUOy3Gu03vqLhkZxT8/fhrTiktR3wzX1BGBHeYbmAQ"
            + "AA");
}
