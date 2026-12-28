package com.newuniverse.nusmp.vfx.client.follower.magic;

/** Where the Sparkwright's gauntlets are at every tick of their attacks. Written by docs/owner/art/follower_rework/sparkwright/kit/hands.py out of the poses, do not change by hand. 24 shorts a tick (thousandths): right, left; each place, x, y, z. */
final class SparkwrightHands {
    private SparkwrightHands() {}

    static final float[] TEST_DISCHARGE = read(720, "H4sIAAAAAAAC/83U7U/WZRTA8euc87tv80VW68lFFmIUoMWTKHLjltggRfKFEKOyWrU0FGnCTaRr1hRZWWxh8+lFiFJZcxE9YGZoIjlis7nISIznp7QWUJu5/J1zOrvjH+id7z/77ned33UuKQvchetwISW7Yu3R3TRIC/k7HYAQ7YJGvsCTXKn1HIsH/VZogqel3BvAZ3A+xbqj2qsLqJMW8Q/6EWTRBniVB2"
        + "Uu5+hhfwSL/K/hNaiWsLcdH8YkQkjWPmmgDymTL2oh5FEIUviSvMXXaYu/Ey74X0ASHDMfxiWYiP9AjvbL61RnflxzYCWlQAz/LvW+6Em/Clr9zyEa2mSr14xPYjrNcmf0ss6gDvv+Lt0C8VQLLTzBfRzWbRzCZv9LOAGpss+bxFLMtPNmu6jIeefbeT92494yXMrdnCoFGi87qNo/jytcqtR5v5pfHPFztJYG"
        + "KNX8e27Uewpz+Se+V0r1Tmmmd/w+LHQ3mp/EF82nuJD5OhqK+MPmn8dH+EeeI5UaJa20xx/AIjfd/Gikn+SWma+J9Dv0oBvznrB+F98n663/Ke20/qPuZvN/TvUzzB+I9Nvt+0e9tbjS+jGySe+QNtpr/cfcNPMjU/1c829O9eut/zgu5585Toqt/wnV+r1Y4G4x/5f1M62fbr5hqt9o/Res32n9zdY/bf1B6w"
        + "dlT2A2bsQQpbnr3UztpzFK49Pa7Sa8NZjHZ20+L+tcOWLn7bf5zJLNwQLMwCwcl2/0EuyiWkriv91VmOl9j8/xIZ4hl3Wt3kNt/jiuczdJZXASfsEVGBZPR3ArCsVJLuyAuwP5WM41/lXdp2Edp14G3KR116AfgjHz2+Q28yV0A8XLEthifimW8du+r1XmO6nHF/NN8lLwOCIux0OSrUOYQiFKkDhYDdGBW7GU"
        + "97LTPK3QN6jLv4IVtlEVwSqMxRw8J7W2tV20kebJdIiHGK/T5tlg8/S1UqPpW5tnsZst4eBizMaHyMmE9sGz9D49wL+5MYj1qu1+NnGC7NdX5AOq94dxlSuR8sAftl8PUrQWaa8bpjP2v865Ooj3QjiPj3O+ZGmV3E/rbV+S3VEpC+y398T2RU9oj1tj+2X33xVCIl1B4g6u5gmt4ZOU4J/FaY7Nr8YNmEEL3O"
        + "32/vB/98dFQRqdgm67b19xo+7mErzot0MPpJhPxBLb91S3yvxnNGz73q6TsIgOwDE+zwO8Xd/ldDzin4IWyJf/+75dY/5fBS/SW6AFAAA=");
    static final float[] TWIN_COILS = read(1344, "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"
        + "/ebz8z/j9W9N3XgAoAAA==");
    static final float[] MAGNET_TRICK = read(1248, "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");
    static final float[] LOOSE_SCREWS = read(912, "H4sIAAAAAAAC/+XUX0zWZRQH8Oec84LTtKihF0CKgf8gBcWXFzPwT46Jos1S7IJMURFssBaGpbUxSSqbpcVAs5piK3Ezwa1yEEh/fCURFU1FgVchjWo6Z6Qr/Z3ndHj3W+vGi7ropvvPvr/znN/zfG1RyHB8Fn000ayWLqmkHvLxd9INU6kC9nMH3+AXZRePwt3O11ALS+0LngRMwPHYAy9Lt51DGyjNGomBhY"
        + "TmDl+3p5xeOeqsglKn1vwOZ21eyEwswCnkNV5pkcv0I3nZb6Igg16BndzJd7hQvuB7cbNzCCpgrc0KfRWjMR177F75FM5RIY2zD8J8mOsZhdF8iBfa6VJnB1C2cwrvM7/ZRaGbMEp9wFbJPuihPPUjYRFkesbgSPVP2lnypR1ES9SHmT7Nfwsj1HfaD9T30kr1MfCU+niM4UZeYGdLvQ2jZc5pfMBcv2v+XM94"
        + "jFX/uM1UP5RWqA83V21+yHbMx1SaKPXSatbSJZrEx0whJHmm4GSu53T7tJTbWbTOuYBJ5nNbFDJC95NCk8083X8dXaFkPiI3Ic4ThaO5ibOtV8psJOU47RhvDv8H3oeFwf+VqL6LetX7zUD1ozBO95ll02SjHUv5znlMMA3ql6qfSl4R6TIR6vv/bzyM80zA8bqf/v1vtAlUoH6SOah+tpsfq/lXXX8/TKBbOJ"
        + "CbuYRvy2Y+QUlOGw4xN9XnqH9E/SDNH+z6WEikn4G5hbfwZdnCByjaOY4GBvwtv3/+wF/zJ1MDnOXv9QR7ZRvn4g9OM5wHn/olwfxkM0y9dfMjwUvfQgef5jqukUouxF/UB2Ci+vlufpz6K27+EM0/CG18hv1cJds5Gy84R+A0pKrPcn20+htufrj6xuA8TVyt86zEHvXtwXkWu36E+j7XD1V/6C7zp7veq77d"
        + "nScUfHQAWvgst/IO2cFPYJvjh1Z4TH2a+v77ME19i77H/vsgkEL7wM/n9Avl8j5nYLNzGJohw67xOLgKvRRvKiQgOdRBKdwq38A0KoEKvmjDOFs+YcD1+n4roVj9T7gcJ9NoU6t+Bp2hKXxSamAGPQ9l3G1jOVP2Olcxx2mAMij9136MqVE/0/W16ouCPobnqb+Gy9W/FvTXcIXOP9ZUq59D59SfkM9gOhXDJr"
        + "5kh/MCqXZ+xXz1b0KJ+luYqz7OfKh+MZ3X8x6XBj3vetiq5x3Gi2WPcxuLnEZ4B9bpPk1wPw+brerzqFP9MfFDGm2A7Rywg/kZ+ZhDsET38x6sUX+P9kMyTTCluv+XKKC+RU5CKr0Bu7jLIufJRxymfdgEVVCgPhxXq080xepf1z7x8VFph0fpbdij/fkHPye7OQK3OV9BNeSqj3T7vED9u9Qd7POL2uflsE/7"
        + "vI+LpYofwp3a5/thmf2n/f8/838C1m2dKyAHAAA=");
    static final float[] SHORT_CIRCUIT = read(1008, "H4sIAAAAAAAC/+3UbUyWZRQH8Ot/Dg8xNzdsLWQpSYi4njV16+ElY5qxxopVRuKXUueWTpuyhJCVpvOl4dbWdAZWq0Q0NOVNUtbkRSwzIOZs9UF5qaytcmJBGhjnuk4nPrS+Vh/z++++97/P/z4nlERS6HnK4nlurQ5oFV/mLN+l32I+V6LB9/lhX67VPp1q5AyasCKUxZ+g6ZRPPWGLXsYQP8fRkIhMpEYitN"
        + "pX+0maqOWawz0yTOvdlLAxvg7XzVeFqH5HhZxmPgfFmBZx9IKvlKDLtFgP8UUZp3LtCqVUQ3dQFp1Amw76MS7irDA5DOMJVLj9/oYulnbtlGw3IvWuGT+HEpqGYXqAdiDogK/lFI6FjHAaSzDLPeNH9QNp0G65x+2UY64E+j/0SRgyv4Ui5t/lqeaj4RSKkO6KzB+Xev1cUt3L5teRM5+Bm+Zfx7D5Fo6aTw3d"
        + "KMRst8b8W9Ko5yTdvWl+K8R8Cq6Z30psfj8nm783tFqeqFtqvtHe32Pv32x+/USebpprvg/lOhAKeDvH/IimIg+73AX/qyZJrz3zJBZKk7uCAfP1NNN8F/aZT+di814nIR+vuBZ/XbPlEz0pi3CnNLjz+MH8LrrLfDuOmp/MKy1PXBA8ipWu1v6fAunQj2S+E/MduGo+B2J+D65a/jaeY/7u0IunkO3WWf43pE"
        + "k/lQxXbfl3Ynzie0fMvwoxf4RnmJ8VOvE0Mtwy84cn5p/mKsy/iPC3vtT8+xN9zQ4df/V11ObzZ187zG/4V/3Owyjl0Gu4Yb6ZM8ynhXOWJ+ZWm3/H+uqyvirNb4a3/VpDEcqmalyy/fqSF3BmmBr6sBjPuu3+N90oJ/Ws3Oc+ljq3D6PmWynZ9rENjToYEni57WNC+B2P421XZ/N8SM7oaclFvO1ju82zlNNo"
        + "DsWoH5vM5/M2zvZjOsPmf8UNWtOQr2z+RVhi/Q6hz/xeetj8TSw0v4cPcI7/UR/DI5SH2/210Ca/aLO8hMPyIabjbCiNS6BCup8TweYHuNV8v5ZhEdUgz/8UNvkpWicHMSYtKMAx8xtoOcU41X2mgzqTz1ueL/Q9LKCAYv99yPMx6+wC5coplGJ3KInroVWUyVFXZX4FXzLfq53I5QLs9l+HJF+kB+1WlUo79q"
        + "I8lERuo7Xm57oyu58V/I3dz269iAd5G2p9vx/3xXrAJ1OVdOIIVoV/em9v+Vv+P/g/AB1LjbXgBwAA");
    static final float[] SPRING_BOOTS = read(720, "H4sIAAAAAAAC/9XUX0wWZBQG8Pc55/s+8sL+OFdR/mlzhlGGxF9BSQpza6sxGZXWNLd0zr5a8KFrDssbu5BN3TRZrqbhtGAmJrUBWqRupqIkMMIQCD6sOac1mGNO3/OezrqWi25a3f8u3j3neZ+QiM6gtymPM906HdBaTnKenNVhFPJuNMplGZX39XOZTfv9SXyNN0Mi1nJ3H828u5+UResol+e5KvM1PGT+nP"
        + "ZhQcph1Eu/3JIKrZNptMefQANWh6p7DtIKyuKZrksHNZXPc4H06CcoSSlEhYyEIpmvjb6biv0xVGBnWB9TKqIMGkepDoUPeQ8vlDEtRmm0DdPkeqj3t/Wk34xm34RH8GPYEO2mmfQUXcABTYaHeC0/G+7TGJZFml2fjIY7vlc7fRle9o3uZ4yY76TZNJd68LH5dK7kojBJ78erkcPuN/M3fL92+OVY5Y+4JH4N"
        + "dSljFKccnqsJl+Z28ADny3mXiZzoHfRJtxyTRq2VOF31ZzCArNCU0k6r6EmerlNciRvjM/b+XleKrGgDrslF+UJO6y6pYfLtuIHHzFdO4JdO4F+cwKf/L3xD7CatpUxO0yUu233HPdaHi24RsiPXMCxdclRadLdspJv+LK4gPeyKxaiSCjhHk+4Bl8pXOVdOO4eCSD5a5RcZkS26V3LpW38Kx1EePoiM0hrr8x"
        + "z3mf6hL/El6+dPWo/nOI5qSYZ58rx+5YdoqT+OatSEqsg79Ao9ww+6cR0M1/kEF0q/bsYSnozl8nt4XR7Xb3wLPeqbsQz7/wW/gV4z/7D70/w4n7J8+nQLXuCpWGm+XNK1ybfRLN+Cldhnfju9Yf9rurts/+tePme+V3diMachLlfCYsnWI/4C5ftWxFFr/qjdK5tnuTbzGdzJ86VLD1o+xdhk+WRIiR7yw1Rm"
        + "+WzCVvOXaLX1/wlXZ77M8syXDm3FIl6B7TIUUqVcv/S36D3/PXagOiQit+2+ufy0+8j2YT0Pmm/XDizkjdgrAyEqa/SATKat/gfsw7shEZ1qe5Jne1JpfhsP/70n/VjA29Bg+zMuCduTGfSp7ckhvBX+8b79t/xfSAdyYaAFAAA=");
    static final float[] OVERCHARGED_ORB = read(1824, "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");

    private static float[] read(int n, String s) {
        try (var in = new java.io.DataInputStream(new java.util.zip.GZIPInputStream(new java.io.ByteArrayInputStream(java.util.Base64.getDecoder().decode(s))))) {
            float[] a = new float[n];
            for (int i = 0; i < n; i++) a[i] = in.readShort() / 1000f;
            return a;
        } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
    }
}
