package com.newuniverse.nusmp.vfx.client.follower.magic;

/** The solid things of {@link FandanceMoves}: a war fan in pieces, so that it folds, and the frame of the folding screen. Modelled in Blender, written by docs/owner/art/follower_rework/tempest_dancer/kit/models.py. Do not edit by hand. */
final class FandanceModels {
    private FandanceModels() {}

    static final Props.Model RIB = Props.read(25, 1,
            "H4sIAAAAAAAC/22UP2sbQRDFh9MfN+fOBIMqg3CVVo1JZ0KaFC5cCdy4cR99AMmdK7uwwU3wJ3DhT5AqpFGhFAIZI1AhC0SK9JKlnbyZt6uTjyzMMMX78d7sLSdNOdYXHXv/VbnRFzmyXr/Mn+uZVxtzW/2sVit0EQElh+Is9dblcEdAXHq1MUdquVyu12sRcyGF7npzBNXNn400AnPhhUOKCZOeOXcCiK5XG3"
            + "OkYOSUNCsXOtSx94fKq/6Uc+tINsNOVj3MPd06pOQjWeqtyyckmzkJAnPvzg+8nDIXUuiuN0dQ3XxmpBGYS14xm7PUMyd2mTkJAnPhxb08FZX6WP2mfTm1bsl8pyxvYG6U9vJUcaPTREnLkjkJAnOJYqrIut4cQXV5C0Zg/g/FhNjoMVHat12cBIE5UovFwt8GU1FJio6WzHeKe02n09FoNBwOMcDrqfoZrKA3"
            + "9U/1rxzoFbrkrTygOvkPr8A7TO+Qejlx9qvpyTrRyjMQVh1SIQRSJ8lLx6bXCVknCq+MFD7Wxgt6z8lsZKNXsHSF19rPtlIO5EPtWvZ1gC5JvfvFK/AFbm6eek8lZ6Ynm5KBsOq8p4obwEbQ65xsuoXolTHbtpdOYs5B8tJ5unFLZ2TpbQyKVHJf35Oa3KJLUu/+9gql10s9N/puerIpGQirDv9OG+qsSGV6fS"
            + "ObbiF6ZfxpbHvpPOa8TV76lm7c0hn5PuE/DjD9UEYFAAA=");
    static final Props.Model GUARD = Props.read(29, 1,
            "H4sIAAAAAAAC/22TMU/bcBDFT06IQTJbW1ViQmJk9YIqtqpC6sDAytKFnXyAmK0TDFTqUuUTMLCxdUCoC0M6WMoSiSFFijp0T5z4+u7uf7ZxiHSnG95P7939HdqnfX7kXPt99JZ/0aH0zYvkeTPSyjBn3PgREShKSVnTS6eDLQJxoZVhblHiYhS66sUR1CB5FlIIzK9QlpBS01vOrRLEQCvD3E6oqUzJd50rJD"
            + "ySLsl0pyjZwbyzTtFB2OjIKd1LryAE5kAtl0tLeO8UuurFUffSKwiBueUVstlGd07pXnoFITDXFOyQcK9zxjlPtA87f/iBvkjv4eq9SCvDnH3TX7UXKNxPWdNLpw8xrq4kCMw1VRQFEk6cQle9OILC1YUUAnNNrVYroywh3m3oFD/EeC8lQWAOlN/QUpmSb7rn+K5OpEsy3Qnv1Vt/L00VNjpxilJJpiSImNYu"
            + "P3QKXfXiCGpgVxAiHrxGWUJsdOMUP8ouSoKIq/eaz+d6DUtlSqPMUZLpTmGv6XQ6Ho/zPMcAr9vuR7CEvsd/u/9ol7+iU5ImJaqf/NQq7YaLxcK8VE/Hyn4WvbFKpEkEQqpvVFmWRh27F09Ez0/GKlF7RdV7VV7Qa07LZmzwKiVd7bXSX1NJu/Ru45Le8widXL39SUuCNS9vek1Fp6I31pOBkOq/pOoLYCPoeW"
            + "asXyF4RZat6cVPIefIvXjmF5d0Qra+jVGdir733tAGXaOTq7d/a5Wtr9f0ttEP0RvryUBI9e0/UlGndSrRc2GsXyF4RfZ/bHrxLOS8di8u/OKSTsiXCf8DlvGUqB4GAAA=");
    static final Props.Model HANDLE = Props.read(68, 1,
            "H4sIAAAAAAAC/4WWz2sVVxTHL7NIoiYEun1rabaSfVLMonQzq4i4EIq7kn+gkMXzLYTSVSkRxEIoZCHBH8jsuohg1nkRXCkRTOPPaBKIMUabl3f7/TF38jK+0pFzvITvZ86559x75oVL4Wy8Hs6GS/DjYTYuh9kwHpcHsuGVgfOyHOs89jwhWB/X5NuixIpoyXKSJ6lSf4sR4zVGMSvioSwnWaOsvxXXSMU2KL"
            + "EkBoMsJwlxp9OpqDa0y6Xe7Br+vz44OZyTEDk5vDI3N7e9vb2/v//+/Xvsa1yUWekRm1QTxKRsBWtSeN6+fbu1tQVqllHMWo99IuLgAxBN2QrWK7u7u6DevXuHcKCkCa6/au73UDnYleV8Q63yVo6nmocJ/iVMsEfq1fnhAuuiRknvatODEiuiJStI1ipvvTt1jVHMingoK0jWqFLvToGYMEuirHxBsk5J3071"
            + "J0VWhCtfkDw4OLh58+b8/PzHjx9Tl8vKj4sSK8KVL0jeu3dvcXHx7t279+/fT10uuzbLKGZFPJAVJNGsz58/f/jw4caNG1WXy05xR2ZFdGUFya9vSphhl+FNpco30Cdav8qviTIrfVX5hsjzfSt/i1HMWl9VviGy1b/y6qw7hZsCVu+hkhWHNfiGr/uVqs2bQoqsiElZg+SbN298xT59+uR+pWrzpjBbehFNWY"
            + "Nkdb/wuF+p2rw1rIyopisOa5Cs7vLOzo77lW5HWX+xIrqyBsl+k823spw8mlqabFlpWPtgIJbPoWZFOWdE+Q09U1QkqC9fvgDEKKgmgCZGOW36UkAQCBRwUtqLzkbZa/crq86GTpbTs+fZUGdVbb+hpI7Poch9PUgPQVkN61VzU3pDfwqxVA09f5Z+Gv4KbCZcGWqMvOq1jp5nz56Ryk5Q0sc7ZIfykaLXTB0e"
            + "HgIMmTXY33VFqd4wdHXkaq+tr69jwptlLOlTbsdUMZL3Gg7SixcvjilwP1Z+Js7zDXG+/77QrOfPn5+kmC0osf33hU2xy8owzlf66g31fWFTvRlOW0/2BFXbFxDcrH/0kGJm+Ef/S/wLUX+m13fZZ15fiaOjI0RBs/z9AoV4Yq2nD9P8sqbfAJzeuFYAu92u58adRMFLz4igmsdfc85h7wjn0Kf3Tsow6Z2nvp"
            + "NNmWYwEMRyRO786PeQhyn4b8NU/Ak+wOenLw53T2eyDOsMXUbZ8Sn3jFqS3qz0cYns6dsgLsoyrDPU0J/yzc1NU/GpWevp49MzAcRtWYZ19vLly9evX6dbySixSCz1jBiLMxeGuyRJYE0KGWK44fMHaIp6s9Zzd4i1COKCLMO6zBCIMkx1ECu9a3KmC2JRlmFNChmC8rS5fDQdF+JC6f+IC/gLfP1s1KYoqHDZ"
            + "rPX04XKfs9H7TVlIlDz0jAiqdja+ppxh0jvP+tnoR1UZmoXXnlqlYY37hZuCyvuXnvbi9zuW89Qvoqw0rNEvlHFjYwMLUGOdzfgkPpFfRsTlMEE/hBhDmSzHOj/Qs7q6+vjxY1NhzKz19GHiFCohEgTWuWdvohjFFLz0jAgKlSBJAuscFx/9BdVut005wzBmvfM8hRqKBIF17omxqgcZft/5Lj6Kr+T/7vwWH4"
            + "Up+v5nI00AUuGcWevpw7n/mRuvEgUvPSOC+q+zAdCUM0x659lnbhjhFA3OykpTjljv8t7eni+y5kb49fAb3OEl+Z3OD+wa/UBrZHcgk41iPer0HNFUmDJrPX0YGwwgWrJRrEsKXz1XYylR8NIzIqjmyC5JElgfx9K+ytzEWu88B7sgmrJRrEsK+0K4RJUZKqLfoD21SsP65P36F0eU7BhYDgAA");
    static final Props.Model FRAME = Props.read(37, 1,
            "H4sIAAAAAAAC/22TvU4bURCFByJskCxhSGPJPALFFn6AlFSuKHiAFCkpUkQ0XjqKFClTUG5JmSJvgAsLtqCwRIRIYSlCCAXJ4s82N+fM3LE3u6w0o5E1354zM175JRKOwi2zyNJuOJY+c+2wMaota3RRd0PhERFQ8kWUtX5m+VgXEIcaXdSRury8HA6H6L11Cln7qQiq1xiRJIG6pGXeIitOheP6K4ieRhd12a"
            + "G5Es+gVJHOdKY419nZ2W99zs/PQZ2g/6dsWd7YQz5hXsVMq8sabdTtkhYo2YnsiVOys4aZlASBuv2qz2AwyPMc1JZTzOynIijMRJIE6rLWljv0fvO5hm0oCQJ1mRpsJOF7mGr+u9kIX2XIXLhyijqtUvLJWOtnls+FK6eo0+fn56enp/m9pk4haz8VQS2unKIuaUVvylq/+SxcOUVddqiu4kR775thLPvMdKYz"
            + "4V616r3UVZxo3ylp0JmSIFCXKHMVWe2nIqiebYFEvfcWZQ5B7TkVxpxFSRD16r1+LLVku57GnMk2fkGuJY37+o3GOur18XhsyGQyEWF/uCCrOQsXZJFBkCRBEv0AX15eXCtzFes3Ft1tBogO4+HhwbQeHx9NS13FrFotpUYMEBrov9UnajVbkiwnzQ/MuHWCXzJJ1N03DZ3r7u7OtACKsD/kZDVnIScbciXiXC"
            + "TRf6+Pa2WuYv3G+lwgOox+vz+bzabT6enpqWmpq5ZlalHd5wKhAYnr6+urqyvVMurdn+Yu8+a+69Ih/hcMd1i4Mvv9/eaQbMhJ+DZI/k/Zm03F+ufb4Ez853YYGMoQjGZai81T0dR9nvhljqoOJVnpk1rpL3R1pgONNxyy399vDsliroPFNkiWtfhmU7H++Tb0awTRYaDZ7jXXWmyeiqbu84DQqDrEFCmvjJy5"
            + "rjqM31fVIfv9/XGilP8oJXwbN9Vt6JtVxfrn22hrxO/LJvJ7mTffvE6k6j5P4fsqaP0DNjyqvc4HAAA=");
    static final Props.Model POST = Props.read(17, 1,
            "H4sIAAAAAAAC/22RIVLDYBSEl4qknYmgINtDcIyqKEQOgKisQOCSOgQHQPQIOQBHQHAABIaZtAqBqGT42X0v/5D5k8z8OyveN283Dx9AeAxfUuDiNhzwKs32xTGb2SvpyzD4AJDCA4z1eSnucpDY2yvpE0pbnKLavDaSqoujSBH0E5QnJIVIhUP+S6K2V9KnCT0VopKyjUpmnfpeXdd92nc6nUi1nH/B2nVZUV"
            + "vpnJ3mM3sr+lWyixQ2PdtGCpsFOxlJgj6l1pGSal4bSbGTSBH0E5QnjPOec8G/YSQJ+pR6W96E5/Bj+n1VhCe8SwdXbuibMYWtsz4vxf3gyg19QmmLU1Sb10ZS/1du6CcoT4itz3vOwZUb+jShpeobVdeX4YydVMmsE++Vje9lqfpGu0ihUDIjSeSje3mqnrV5bSRV+18QkddTlCckVUUqnNXFSBL56F5/uFlv"
            + "o5YDAAA=");
}
