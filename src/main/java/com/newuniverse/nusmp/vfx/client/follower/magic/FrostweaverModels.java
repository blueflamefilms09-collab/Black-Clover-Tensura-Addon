package com.newuniverse.nusmp.vfx.client.follower.magic;

/** The Frostweaver's solid things, modelled in Blender: docs/owner/art/follower_rework/frostweaver/kit/make_kit.py writes this file. Drawn by {@link Props#thing}. */
final class FrostweaverModels {
    private FrostweaverModels() {}

    static final Props.Model ARM = Props.read(88, 2,
            "H4sIAAAAAAAC/42Y629UVRTFzz0zxXBnoMQEI38AxBgMSTUkJiR+NOoHMSZ84BGQYohQHmk0lNcwlihEa1WQGlQeOghNQdsqpKkgLdOBqQ0TtJAKlNKCNdVSCAWK2scc19773rmdBwyTMye36fr1rL3XPXfOVCm1TM1WszAr9ZxVgVlhnmNbvuTEcn4X4broYJXZ/+lYd6/p7TdKm99YLyzrzVli7bAvSSQRuC"
            + "4KlbZi1P7YUXu0Q2nSmzZhRU+sidkGRJjfRbguWrOsFmP3nuMYoGa5a5k20YvPQAiE4XcRrosqQl2flPeeabvTHOuntciVU5GeMJP+AGZNzqimieV0rXTfgOn+03R3/4GBus56HRC9SRLLzqgmEHZY6SN17d//cKG6+jCGrGViwoqeWMPOmARho2u7v/qpanfDzp1VGKCe8zogevFJtTAJIhBSOnrmZmtiKBo9"
            + "jUFrFTylpqhpmJXaPKGQ1ypUc728dMS2dOSbHebLiiHDL1TRx3phWW+2EuvlBSqsI++saNy4pqWnpxdD1jK3hRU9sabOywuU0ZEVSw69uXB/LNaKAWqau5a5LXrx6eWlI4GQjry//kLFlquuQ3HlVOR/7Ff6C5g1OaOa3LzMuBd+2up1QPRmlFh2RjU5eUlFXl3kSljRE2vYGZNOXlJRqq7NXgdELz6pFiadvN"
            + "IdIt8eNVUFrHNAK3UQc5l+Rj3t5WUlbMtKhErjGA5lmyFrkO8NYlmvivWr4/MCFbYSi+dVYXR2dp8//7uySW9uOCzriTUdXl6gjJV4/ZWtGI2NJ5qaoqDEG7OiF59eXlYiELISq4qPYMDe2BgcOq6kok69kucSZZEzqilnXrbnCizr1WW9iuqSLrh5XbrU1dV1zcnLdlwJy3pijSFnTDp5RaNnTp6MxmJxDFCp"
            + "boNlvfikWph08kom0xy6eaGHZg+taLY/Ul7n3LxEb0pp9dx54VEjdbl5gRU9sQ/Kq6UlTvehLd4clvXiM3dew8PJwcEhOBRXUtEM6qGZnj8vzxVY1mNemZ1X2v6yHVfCsp7Y7LzS9pftdRss68VnZl7Dw+l56V7kVagT6EiB72U0ps+3PjuvyE6zt/K/1HNjUI9QD5llvWrzHcqZV8kbNSiKPx1Ij54Ly3pis/"
            + "NaPO9zLy8t3oQVvfjMzOuDzZcrwz2p5wa7EqV10IfErW99d/LkpT1XYFlvHfDdy5OXFlfCip7YB+QVd5+HXrdREevFZ2Zemc9DJy/00MymFc20XHnho9zbX5RXws1L9MkRWj0zr7KSnzeuiXrPeScvsKInNjuvFUuqly86kHrOF7r3BljWi88c+2vT2ljKIbsSZXIh9TC5IH9enitUxPrkfOrhw/MSV8KKntg8"
            + "+0t73QbLevGZLy//FOQ12Uc9ueBfhLnRvy07L5wPD3zmfS7f8U+nHjLLerXXX5+d19tvNWxa24LNdeVKj6yFngvLemKz8ypZenj5okhTUws957XjjVnRi8/MvD7a0v3xu9dTdYkrVlqv+ft4/ivv/kq5wv5ivTXX/3d2XihHHvJyH4orZkVPbK684s3NsdR9mOo29hfrxeej5UU9NEtpRfNirrwQ1hcf3vPycn"
            + "uI/cV6M5NWz8xrw+pTuOe9/SV5ESt6YrPzWlX8HbZYqq7J7r0BlvXiMzOvbRs6KsPXYG90lByKK1Ym66iHydr8eXmusL9Yj7kv7/4SV8yKnth8z0Ov29hfrBefmXnh+JSe1wCdN/yddD4seJJOLAXP58wLR3rvvOEf4x4Sy3pVXLAgO6/S5Uc3rG7G+bC9vYM+K/0DdN5glvXE5noeHlo2f29Dw3FsMTpvsDdm"
            + "RS8+H7i/cKCiMxu7koo6C9bxXJb/fOi6ovMh6dXlgvXZeV28eOXq1evOtzbbcSUs64nNzuvUqdMnTjThcxmDzodut+l8SHrx+dD9ZafyGqPzIa1otufK6+sdpmr7zXF5dbp5id6U0urZ+6sZ+wtF4fQ7Lq9OOh+Sntic+2vlkmpUJ3UF3HuDzoekF5+Zeb1X1o6vzCMj5u7df+jMxq6kohnUQzM9f16eKzofkh"
            + "7zuuy8Uod553zIroRlPbE5n4f4zuue571u0/mQ9OIzM6/794dTR3rqIb7JP66eULNwFVf99K3ZmqrmBNH1QDm9tQpaWo2vy9KmX73E/3MglvXqWesFpYLoOpFEBMM4brW1tba2xuPxmpoai/6/McfccljWE2tiQXSdSRBBo1VtbW19ff2uXbtwAUq8MSt68TkJeTEJYlJIqxvjXqDElVQ0ag1gHrZuKk3OqKZA"
            + "OV2n54VfpVyBZb3617qluBauCUQQ3T927Ngv/EJ1shZcCct6Yg07YxJEEN2vq6vbt29fHb9ApboNlvXik2phEsQk5JVe1/9kMs/fkBIAAA==");
    static final Props.Model HEART = Props.read(12, 1,
            "H4sIAAAAAAAC/4WRwQ2AIAxFf7jpySEcwPE8efDkeAzgEExARWqxbTA2kRDDy8MnUOYErxFr3SVg3MYw7PXJZZ9JDQI0Vc/TcrOeSmoQaKED0GyjsiatSyiaLCsOIa3rOR+90VPd72JKajAVNOldxTa3NQn731Ao7tAv33Nxk0aVN/6G3nXXePuL96dhtOW/KOeK3tJqmL9sXRd9oImQiAIAAA==");
    static final Props.Model NEEDLE = Props.read(64, 1,
            "H4sIAAAAAAAC/4WVQWhcVRSGjzOdGd8LTFa6EjcNUrrqotAs3CS7gBYKbnQT7ULcBIquZEDG7IVgNzorC0UMyBSDNCvjpoSEyaJm0anDpJrkZUgqGs2k0aTJXP9z/juZ5L5hOuR/nMX/cc/53z0vUhBxx4Kf+w+PJfdIRvD8I5rOdqLPTU3UTXfmJxn63aGyrql+stEeiH9MTdQB5f14ygWl5BWy8c1sJ/7A1E"
            + "Tdh5ILeqK8rKfIZbLxKohfTE3UfTqEv2DsiPrJDo1nO0NjpibqkKKfmVgOZKM5zPSDqYk6pEZ6CYhkvnM/yhieDeRWj74wlVGXUx3CzwTcz+oni9zq0YmpjDqgvJ/pgZI3yCK3ejxlKqPuQ3UT0FPkLbLIrR6vmcqo+3QIP9MbUz9Z5FYfettURl1OpwE/M7EcyCK3evSTqYw6pMZ6CYjkltz3MpHTGzWdLUVf"
            + "qzKtaDrTCjtUPxNw8znLX1nkVoojFai9kPJ+pgcKN8pY5FaKP1VlWvHNflQ3AT1F3iGL3ErxjgrUar8O4Wd6EznLX1nkVhp6V5VpDY2nKPqZieVAFrmVomUV5ppLn2VbzNtb6G2N7fJdU59d5laefgHg58YNpnxXfFM2ke8woBqN35Jke2trp9F4oh2qn2kzPbIhtbm5DRBIkuyAmswtuGU4F9xtkXwRz0k8l4"
            + "vT+U7xW1Mbdftchy/R7+4o6+6on2xxL98ZftXURh1QXX9uQa4pxadbHn4PxGemNmpPnZycHB8fk5JreqJM6SkyRba4iu4OTG3UfTqEf9LYSfWTHR7HOR+a2qhDyvstE8uBbHEO5zwytVF7Cu2hyW4aXarXrWV419RE3Wy328/st7+/302jm7z6OWlIHRwc7NsPhXbYS5sT+Q4DKkmSQ/ttbW1ph+pn2kyPbEjB"
            + "DxAIClAXc0/cilvLX3Yr8mZ+2i3JN/nrbslu1JcmfDeyrbVfk85h786bX59yVSkZJav/v+KMCd+NbGt7c3c72XUneNOegh8n4olTSMmo/f/62ITvRrbljhyOO90U+q1P9kbW/n9tmPDdsA7PUnRyoon8n2Dv5Z+7FcyyHt021VDXgq2knxOBwrnGYpb1OGuqoa7hv7AOdYaCnxPhFFJyFbOsx5+YaqjDs+hnn9"
            + "YbWcyyHm+aaqhDik5O9FrhI/dQbhW+cg8xyyLelaqKuhp+bczPiUDJFbKYZRHvSlVF7annB/pHCn5OhFNIyRXMsoh3paqirqY7JIUTrTeymGUR70pVRR1SdFpXbqNw3z2W1wtP3WPMMhvNmCqoKwHFBKwrpeQSWcwyG4upgrpy9EwnwlXc3vyLFGbhRDiFlFzCLLPxLVMFdSXdISmcaL2RxSyz8e+mCuqQushN"
            + "sS17X9+1e2CbEuzX+Tvv/Wt685WSUbLhfp2/8/TriaAe6J0kG+6X7vLRuQ5J4UTrjWy4X0hvJ/n7dJfp5EQ39F27eduUgfvl/Zzoht4Tsqn9SlHwc6J5vZNkB++X97NP641sar8wEda54yk6OdGMvmuX2KYM3C/v50Qzek/I9t+vsxT8nCixO2zs4P3yfvZpvZHtv1+49sf/KkUnJ9rwt/f+i/bL+znRht+Up+"
            + "n9SlPwW1d6CqkX7ZdPwPpkb2TD/cI43V3elcz/oKMaEYANAAA=");
    static final Props.Model FROND = Props.read(15, 1,
            "H4sIAAAAAAAC/12QMWsbQRCF53YtrL07pwnGxrhIEUKKVKldpHSbRlUqHwYb2XBgSC1cBUKqFHGZOhDc+me4CiFExQnlQAgkdAjrhHS3eTNzjoMX3jLF+/a9WSI+wQau98GNKXkyJR3Evaja2oF64bcYWq/XXs5qtaLGo/7gpPU1uCXC/YqdTGy9dZ245zr/KAxMsafxv9w8s6+JcD9jpxBf2jbutS0ilKqqij"
            + "bqNXej5nBufci50SiquCVnRhD8i8ViuVxiAHX4sIvm1lecGzX7cGZ07TowA9FEUFcPu2g3/5N7spMJbheftq1uVNe1ULRN1v/2P7if/yWJT42nfXdpa/dJlGJO/X+HjPpp21f0HP4ZvVPWFSAqUYo5HY/HlZzJZEKm8UuipigbHtk6PBelmNPhcIiG2CvLMlDi1Pf9H9nuSet7sItWXfeRZXJ3afJHDe93wfvw"
            + "fw7eKItWXbdigSpMPp1OUQ9Zs9lMstiv3SRFWbTqhl2WycMjkw8GAyBlWfb7fVDi1Pf9Hf88tTYv7B5aZe6DKMGcPGp4vwveh//YvlAWrTJXihLMyXw+199AnGSxX7tJirJolYUnogRzgq+DvyiK0WhE5i9OpS1cKgMAAA==");
    static final Props.Model FLOWER = Props.read(32, 1,
            "H4sIAAAAAAAC/4VSvWsUcRCd/e0VtxtCLM7CPyAYhcNWvEAKm2An5CSksrAIiKBsEwhYBCwlaexShEBSeIImRQgEA5GLrGAjh3iHSZHq8iVcSHHI5XacN5MvF93MMXNTvLfz5v2GBmiAZ0kqPfFWKfZGUJN34b0gCT9rlqUvN5vN3d3dQw3KGcbw/jC1KEblu8FMUO55jsxXgpl85deloFzuGk1QAZUPDW/cnt"
            + "68C441K9KnWPxRFFboqSjsc45iLvIKxd1GWuFvDWZOkkRYijG8e0it7mtqU+tkM62QLwXl3A2aOHnltaW+MLxx0wr/ZvEbaKP7qvMB5nYTzE0rFAPFxrO9DGN4DjCr+x6zsj1MAmjrNqHT8Ma9wsM63heVZ5NhvB2qN/JvDxMNmaUYw5+s4r1QKc72sNPC+6JSwfDGzfYQ7lEZTvIRnKEanHE3/+uh3qFhDA83"
            + "XAQ3/FK2h3DPn4ST/rThjZvtIS6Qj3CNonMFc3FdVMv20DCGx0X5JVyUi7I9xAX607hGf9Lwxr3iDo9pkD/RHRqk2/TTG6cSlbxx7g8fibq3miQ9bW9vNxqN870Uc4o/cKM8TT+kPgv7BH2EzLuwL+9SF/VNp/RiIm/iC9yPL6Rn7e/vy0udK1TMKf4WpvB1TEzPSt3GoPwKXNX6WL4wR3Oo6VnfNc73Uozh+d"
            + "CNejkqoGbvRYii/BBjtKX/WzQWbIRJMKUZSR+Ztk6nA4WOa3QWRcPzIrghCWNDM5I++qIRx/H6+jo5wLlmXMODy4vhUJiACYb00QeNpaWlhYUFYRXPRilT8KYzfCmMIc1I+qipUa/X9/b2dJaoOt3I92bAl+pDme40FTrpXbvdvnDeXagSpuK5Cy6UKVMY0rtqtbq2tvZVw2bxonENDy53VRlpOuldpVKZn59f"
            + "1hDW2IUDhjed2EWZwpDeyRPv7OwcaJD7AzyYed3ABgAA");
    static final Props.Model FOOT = Props.read(168, 1,
            "H4sIAAAAAAAC/4WYUWgU5xbHv9nbJLO5STYbbNwo7iYxhVKqaEl9qFTT0BbpQ5pKJSIoFSoUkRBRwfpgUWwUobKKQvFB6o2CtiBVLIgPgVybB3NzvVoTExs3JiIxKRhjr25WBe/9n/PfSWZ21unAGQ7y/+18c75z/vnGuphpNqY2ZZrTZ2tTVjJ9ti5mJY0p3Wu9jDRpdCPvHnNdjj7RaJofPkk0WsmHT8iW/m"
            + "ldi3RqHEN+zEtRX9Vumsd2VbVbybFdZMvesU5EXmpsQr7JS1FfUWKaRzorSqzkSCdZKFtBSLyL/F0vRX24xTSnFoZbrGRqIVkoV4CQKEBe4KWoN8Y0D40bYyWHxslCWQYCYfrL3jH9Xor69Flh02dFT7b0H2Y40qpxGvlpL0X9wyeyzodPZG1kyyrMuciwxg7kO7wU9WO7pCZju6QOZLGq3VidxEfIP/JS1I90"
            + "Sv1HOqXmZKFsAiHxOvLXvRT1eBvsdWqh7C9ZKJeDkAghD3kp6lE/9NXQuPQSWdRwEjWU+AX5L16KemHDLaIPt5At/afVGTmk8S3yb/3PCrfIOitKZG0VJWTx+4fwHIk1yNf436uiRGpS1S51qGonC+UGEBJvIH/DX8Oqdql/olFqnmgkC+ViEAjzFNV46t+vRKPsdW1K9rc2RRbKlyAkupF3+3sDM4a+qotJL9"
            + "XFyEJ5DYTEMeTH/H1YF5Merk1J38ovCFt6z5yInNPYhHyTv+drUzIviUaZkUQjWfw+ZksD82XyzFeiUWazql3msaqdLJSYLQ3Mlynwz3JVu/hARYnMfkUJ2eCOol48J9wiPhNuIYvKD6PyEqeRn/Z7VLilTv2Nnka29Ih1LrJBYwfynPmaVabP1uwJ2dOFtT+HbI8fXkZ++X+uy9HTzeLFIXvyDFmXHx5EftBL"
            + "UU83i+0P2Q++Juvyw3XI13kp6ulm0bUhezRN1uWHbyF/y0tRTzezn4fs4W/IzvqheY7KP/dS1NPNjAnZqWayLj/sAdXjpainm00Xip6syw+PIz/upainm02ekbWRdfnhZuSbvRT1dLMHX0sdyLr88D3k73kp6ulmo2mpOVmXHxYjL/ZS1NPNhr+R/SUL5ccgPna610tRn3XCZuklsi4//BH5j15q1jnDLaK3n5"
            + "N1+eEu5Lv8zxI/lOmQtUXXknX54SfIP/G/l/ihTKLUIbafrMsP5yGf56+h+KFMvdQ8XkzW5Yd/oBp/+PdL/FAcRva3Zg9Zlx9eRn7Z3xuOm0kv1f5M1uWHB5Ef9Peh+KGw0rc1e8i6/HAd8nX+nhc/lHXKjMSLybr8EPNl8syX+KHUROYxtp9scG9QTzeT2Y+uJRtMUU83E5+xn5N1+eFx5Mf9HiV+qP6mnkbW"
            + "5YebkefMV+0XqqxHx86r3laYnG6q+b5Qz4d/w15JhEKle0OhP/UaGBgYHBx09Au6MR3XF8QKk4/qyeahpqamgNy+fdsY6mOfYhLPz+0qTI6vJBtMUR9dErLvLS/vLUzeGyebh3r8+LFDUW+PwWF67QuFybvfkX3le+Eyhnp1sx+MKUwOf0U2l3qq161bt5SifnqesNNNoiebS01PT6fT6Vt6GUP95HVZ56N6WR"
            + "vZPNSzZ8+cFVL/4LzUZHyl1IFsLvVfvVAK3S/q7y2X+t8bl5qTzaVQQFTeWSH1w72y13e/k/0lm4di5fVZ1Kd+UCf8SnqJbC71RC+HyurB2mOity+QzfNeeFZ/f79Wg3pZZ3SJrK28l2weCrvcrxffK7pEahL7VOowt4ts/ho6FPVS/wXdUvMFMbLBz6Je9rqmXva3ehvZYIp6dbMvpJdqviebn8JmaQ2plx6u"
            + "qZe+rd5GNni/qJd5WdAtM7IgRjaYol5mM/apzOPcLrJ5VohJcSjqxQeiS2T2y3vJBvc89eI59pj4jH2BbP75AqLdS33W39TTyOaZZfSh86xZJZzwTJGdflE7WOScDxdrYLVW12DftVu/9TouSj3dLL6oyJ48SlbPhyc0DiM/DGTg5r8dinq6WayjyH6wnmzZ6pnz4UbkG1O3b/5+67pDUU83i24pskdvkoXSOR"
            + "8uRb4UyJ3B3xyKerpZuKDIHl5LFkrne9lCbt3u/4+Lop5uZkyRnXqTLJTO+fBG2WpzA4jrvainm6VfiJ6sng+bNE4iPzk0cAOPcyjq6WaTR2VtZPV82KmxFflW7wqpp5s9WC91IItVOefDD5B/AARb5lDU081Gb0rNyULpnA+jyKOo/N2hfoeinm42vFb2lyyUK0Gs1L/mq00Iz3LtV1avbpZ6U3qJLGronA/P"
            + "Iz8PxEXNOiecEPpwAVk9H7Zq7EG+5+5Qn6sa1NPNZG3RLWT1fDis8Rnyz34fuOGiqKebSR1iHWSxKud8WIO8BpV3rZB6upnUPL6ILJTO+fAxqvHYWw3q6WayvzVnyELpnA+7kHehnXJ6w3Ez6aXaQbJQOufDw8gPD3nei3q6mfRtzRmyej48pLER+UZ/z1dvo5vJjMQXkcXvO+dDzJdZCsS1QurpZjKPsQ6yub"
            + "3hnUrq6WYy+9EtZHOp2/3Xc3yjvJduJj4TLiCLyjvnw5PITw70XXNVPqtXf6OnkdXz4QqNrci39t9we9SsMv0C94z6YSbrhys0+pD3eU+V1NPNcM+oH2ayfnhO4xTyU16KeroZ7hn1Q7BljTN+uB35di9FPd0M94z6IVgoHT/8EPmHXop6uhnuGfVDsFA6fjgH+Zycb4eCWTfDPaN+CBZKxw/vlzWa+7nfKaKn"
            + "m+Ge0V/IZP1wg8ZF5BdzvolUTzfDPaN+mMn64TWNfcj3eSnq6Wa4Z9QP9b1m/PBz5J97KerpZrhn1A+1hjN+WIe8zktRTzfDPaN+qPtl3gbxtnZvY+7XDfV0M9wz+i9gUUPHD39F/mvOl++Mc4YLRK9+mMn64W6No8iP+p8VLqCbydrUDzNZP5zU+BL5l/73im6hm0kd1A/BYlWOH9Yjr/fXMNZBN5Oaqx+ChT"
            + "Lrh9ZryF/z71d8Ed1M9lf9ECzq5vhhH/I+f284bia9pH4IFkrHD08hP+Xvw9pBupn0rf5CJuuHJzS2I9/u7/maM3QzmRH1Qz7L8UPMl8kzX/FFdDOZR/VDvpfz/4eYLzPHP8uxDrqZzL76odYwqKOop5uJz6gfcr8cP7yI/KLfo8IF9Dd6Gln1wyaNfchz5mtWmX6RmGu3Tf9UvcRuM6Zsb+HLyG6N3ch3eyiL"
            + "errZ/BG77dE4WSivgZBoQt7kpainm1Vesdsm3icL5QkQEnHkcS9FPd2sPGa33a8mC+VeEBIh5N4aWtTTzew1dtvIBNlginq6Gf5ytt29TjaYop5uNv2T6MlCOQxCYgPyDV6KerrZo3FZG1koz4GQWIx8sZeinm428b7UgWzwCqmnm92vlpqTDaaop5uNTMj+kg2mqKeboX7oJbJQToKQaEXe6qVmnTNcIHp7DV"
            + "ko4YUaK5Cv8D9L/RDTIWsrj5GF8hAIiTLkZf73Uj/EJEodKq+Q/esaqh9i6qXm80fIBlPU081kfxNzyQbPF/V0M+ml6iVkg+eLerqZ9G1iLtng+aKebiYzgplck33WX8yX+iFqIvNYeYVsMEU93UxmvzxGNpiinm4mPmOvIRs8X9TT3+hpZIPnK95hNUz3JC5ZDdBfEirege7t+fvu4pfFezVCyEM9PT3/ci5j"
            + "5u+0GqbqyFI/f6fdNlWXh+rt7XWoylarYeIIWeorWzGVR4KpyB2r4f4BstRH7sABDgRT9jKrYXQ9WertZXbb6Prg9zLGahhZRZZ66aiRVa+krl69iq+bHtGTpX66J/BZSk3VydrIUj9V94r3AtKjlzETR6QOZKmfOPKKGrqo+wek5mSpRz3y7xdXqNToetlfstSjKkG9odTIKuklstSjouirXApF4PK0GqK3l5"
            + "GlXlh7WS4181JKydoid8hSL+uM3AmmpA6VrWSpl5pUtgZTUvP5O8lSL/WfvzOYkv2Nd5ClXvY63hFMSS8lLpGlXvoqcSm4htK3ohSWeulh/7Mgdu2XzAimUVnqZV787+XdZZnHylay1Mts+mvo7UOZ/cgdstSLD/j3y0uJz9jLyFIvnuPvjRlKq0FPI0s9/S14Kv8Pt4aii3AjAAA=");
    static final Props.Model HOUSE = Props.read(31, 1,
            "H4sIAAAAAAAC/4WSsUsjQRTGJ8vs7u1ucsbeP+BKy5QWVxxWCldYhqssLCwsrIJsleZARKwsUhxoceqiYhWFOxFCtDhwuaikSERs9M4QLeKG3b337buJMaAO8z6G8P3me28zekmI7kSQZzVnuhN6CWq5ZuQUUMaK5RorcbIeHx87nY4Q8EtPL7GaM9IDK70XKVpMcZbyc6K110ftKery8rLZbAqhUsByb5z4Ik"
            + "ULWfCwU4j0ulKraDacWbNhLxgLqO7DXff+rn1zTRtZuJ+7gl/pIBXc/yVQUeZHc0FvQYOsEO+LrHor4+rRUISSWsaVWty3QBljoIyxIMss32MR5RSSOqLz0fVN3NtPFJycIkTmk95yxokYZwI3/GnHvc0d4n5kwa/6VG5FP6c6ZVDQpyxQmAmzYSbM9nyuThkpUL3FLN/z+lzKCYon4sS3OuSs/i+P6V7/GtF3"
            + "+qdF6jOrPNPpF2jaNQuZAsrQ0q4xMBco6THLfqj0QKW/ooxlopY9zzs9Pa1Wq2tra6KXAhZZrJzVT/m+v7Ozs7m5eXx8TC99V/slb8MrVv2DvO3uQh3XiNKFpDRnsENNG4Vf5lnh10bfpvSKtp5ahEazekUvsaYWX6K6tIUW5OCHphaDHPzQaPZ1SuasfDiljbIOzYdTMge1ts3IHkYZNWvbqG1s/Dw8rB8c/P"
            + "7x41wI+OM8WOjQfJwHG+dtopxhlFGziapUmltbR4QQyBRnKT8n2m0iJlFEtY1atXp1cnK9v++Xyz79SzmVpXrjRIsoexJFHRK1tPSNNmUlHco5co6kHliz0+GInIM673pv3qezTx8iiiL1ouCPV8FCs9PxKth4dZAKw7DvHaoUUOznRPuLHtlnSfl09oNkKUqlgOXeONFuU850Uj6d/edvnu9nJ1P/szTKmU+q"
            + "SOfiIMUpStEhtG+uIp2LFxcX9Xq90Wicn9M3/Aedai7higYAAA==");
    static final Props.Model FIR = Props.read(53, 1,
            "H4sIAAAAAAAC/4WUT2hUVxTGz3tv8qK+zCSLbt0UwWWWibjoMFBQjAsDUaslqRlNRjGjSW1jq05eYgJNuxDMHyOCBFdCN6VFMosu4kKspPm3FFy4y5CgBCGIOPNuzz3fe0mY3nm5cC938f3e991zzgz9SaSG1N98Nqt/nJLqoPt8TidH3CD5l+wM3zNK1srKyvLyMmuhP0S8VJtT4lPY5BwTJdkZvu9QvFgDPb"
            + "O0qvX0O9jkOzdIHZSd4XtILcuK9MQ5aVhnoytgU18y0S47w/cqKtTL6/AisKmTTBRkZ/he9S43bT8lcsad6+VBq2XfTPDKKu6bIfJG6oJkQe+E7Y0kbFDvZEV6sESJP/RpP/00783WvW1I8ybe83Vvv277tr/woOtyYaDwIKKgJGKvY3A0e5VKpY2NjejL5UHNBq+0HqyZei+LCPrISyf8NK/TGhIOFGY6c3f4"
            + "jCgog2O6DnA0e62tra2vr0df1qwzrvVWC1gztSkr0oPdqaGbNtXwznTXlaHthM44lLoOVhGOe9fQTev6O+O65lYL2L27vOOlE6LjhoTXOeHlAueMKCgxS3CsWUPxSjxyi0HKGq73yyfIb/CDF9aRBl/dNlMLCwuLi4vcnZRb/HwJFL7A7+J+61S7U+Z/nsh9/6s+b/zGeUQPVt1mr5dwNHuxEdtFXuUT9X4wFL"
            + "zgbD5YM/WvLKLPl9yi9SGk5AvmhH0/3dcJb3FOTgg92OBlg0+jcDR7LS0t7fIKhup955niF1lHwcbX0PrgFhOPQOELNWvY0/+LTqhrCD1YGmWvI3CMTwi986zet4ato5zNBxufEJ0NKTjWSKhr2Ccnz6How7mSWYJjzS5LQvvegdlKp9rycpUmVWlK8z/4Qz67q6ktWRMTE9PTPPPQg+VcPPmVTr73G34p3X13"
            + "v8kOZq+NRRSUqptdeuFo9pqcnGS76MuVJi9HnjrUlCYHbE1qamqKKdGDDRP2H5i1nxgSXrw2du7izWx+dJsSpeplr8dwNHuxERKKnjwvZ2+Sw/o3YGsmlBpCH7KS0H7C93uGhNn8GNeQKxlRUNJjdnkIR7MXG0lC6O1NL6e26A1XrwI2vsvQh15IKB03JLxwdfhs94/Z/N1tCrMhswTH+C7T61RrZVV91UjBcV"
            + "X+4qb6SAl9VlOlXYsnSvRgifhFVFlNtarD1QnbOnrOfHfj1LmrHDKioFQf2aUMx3gv6IPjjUTPNUUJsPEU9GCRUB1OtdrN1QlPnu493TXQfr7v7IUfIgpKnY32w3GPaoienjeSNaerx5Sw8RT0ISsJ7eZUK73+X8KOHs7Wfj7PlYwoKGm/zgbHeC/orblG7oGmVBlsPAV96CUJ0XFDwo6dGoYumA2ZJTjGe/0H"
            + "ZfW7Ci4LAAA=");
}
