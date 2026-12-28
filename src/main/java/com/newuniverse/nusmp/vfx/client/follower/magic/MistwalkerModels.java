package com.newuniverse.nusmp.vfx.client.follower.magic;

/** The solid things of {@link MistwalkerMoves}: the parts of the grey heron and two clumps of reeds. Modelled in Blender, written by docs/owner/art/follower_rework/mistwalker/kit/models.py. Do not edit by hand. */
final class MistwalkerModels {
    private MistwalkerModels() {}

    static final Props.Model BODY = Props.read(69, 1,
            "H4sIAAAAAAAC/2WXX2wUVRjF79zZ7WLcbZcCcVViePDB+GJjjDG+GbsJD8ZowoMvjYZoTAgmjUYFNSBYpahUitqWFoqytLQCVkT+bqEICgRKKX9aQUotSrGIGh4KdtudGb/znam6dZhvsg/nd8+dc2a2i1kW3zlmzMPxo3+NmuXFD+SWOI8m/sy1mIg74rg6afmc3r2v6/Tp02fPnt361U4T6oPjel0CKmSFsF"
            + "YnDbKvr6+3t/e8HsaE+qVw9I/AhSwI19FJgxRk196uL7fvOnfunFCql2vTWFKoNbmLZEFEjE4aZPbAd3UbOt6rWbexpd2EenFcOTY7WJJ4etySVSLQSYPctud4Q2vXJxv3bWjfqzsUvdwdrstBkQUR9XXSINdv/V7O+pYDDZsPahrQL4OjpCcuZEEUeTppkGvbvu3Y1/35luynmaxQqjeaPzMnCyKW10mDbNi4"
            + "vbPr+02bt1TXNptQybTN1eSaiWft/SVfT5xAR0jccW3GRGymtf3LkydPSuw1tZ+Kl+qZdnAXKLIgkLi1NgPywoULAwMDN/SQNFTPtL1+uJAFgcRdx2ZAnjp1qrV9mxhJ3SZslml7/cWv5V8gCwKJR4zNgGz+vPWdD9a+sbxGd0g90w7uStTlT5NVAl0FNgOyadM3tRt21bfsX722DTuEnmmbq6DIgkDiUV8oIe"
            + "tbD9S3dmlrR5AG9Ezb3g8XsiCQeJFnMyDXfLanqeWb2sZ2eUI0edEzf2ZOFgS6iuVtBmTVqsbPMm1yU28sqzEmbIdp311a5Y3ZrdPL/Cp0hMRljHw2opfwx8bGLl3+VXaoeqbtD4MiCwKJyxiQuVxOkEAPSUP1TNubBxeyIJC4jAHZ398vdgM/XR0fHzcm1LOpeSVPBU+QBYHEZQxIQV59q/rlxVVn+i6Cgp5p"
            + "+8OJfHCerBKBjgH5UX1rXcv+hs1d765qwg6hZ9rO3aDIgkDiMgak1CRn87ajciIN6Jm23QoXsiCQuIwBWbdpf21j24qP1utbGerZlGZOFgS6kjEgFy39QG7t7A+X5NaEUmWYdnzGFvOiXVH6pDMLHSFxx3UqTMSp+OXXP2/duuV5nvZFPdP2R0GRBYHErXUqQAb/OeSZVz3T9hbDhSwIJO46TgVIMRr8+drQld"
            + "/YF/VsanFyvr2dLAgkHjFOBcgffrwsdyTnxcFhUNAzbX+0JGr3klUCXQVOBcjl79dLWeu2fKdpUM+0nTgosiCQeNQXSkg21fTFYTmRBvRM266AC1kQSLzIcypAyvehfAOIkbyYSF71bEozJwsCXcXyTgVIPIH9AxcuXWFfqmTapmvmw3a+0zPjcfcOdITEHddkJZLs1d9uSFkSu3yQHaqeaQePgQpZl4lLAVmQ"
            + "U/pSfdjUg3AhCwKJu47JghSxPB5ipBT1TNt/cPofkTvJgkDiEWOyIC8PX5c72vXtOd1hqNe0g8eS45Eeskqgq8BkQQoif4be+7ht8/ZD2CH0TNt0gSILAolHfaGElD9Acr70+sqFr1cjDejDpnrgQhYEEi/yTBakvMhi19JxsKq2FclDH+avmZMFga5ieZMFKcjl4d8lELk18WI7mrZ5ZWaNe8aZNTMemYeOkL"
            + "hMSj6nmN5kX9Qz7WAVqJB1mbhMCmRhX9Qzbf86XMiCQOIyKZB0mewr1LOp6zPmReNkQSBxmRRI0e853C+n7pB6ph2sKj0TrSGrRKCTAin6N1c0ycsiH7BD6Jm2eQUUWRBIXCYFcv7CN+Vcv+3IOrwp1DNtZxZcyIJA4jIpkIurGnYf6hMjAZG86tmUZk4WBLqSSYHkHcmpfdlPppe5c9zK5GqzyM4uzZv7nNUz"
            + "krZN7mWBPIsdphdjFvDlyufzzc3yK8WWl3xon7FjxY8YE7K6TqzMLIiVOR0gscKJEye6u7sn+6LSfajkea/MGZre6U2jI9V21PRinI7CluliOxNz80NkuQ58YmV2FCRW6NbjHy9V2tnFydxcJ1JyLFdJR7cxtjLagCmKu41F8Sle6uIMxd/OVZINHRtvi0UbMLGVWKHQi0ozEO+9+Zx5PlF5s5qOUMfqMEVx+B"
            + "V60cXciM++eZ4s14FPrA7DnU7xYvK8aubsS96pgn+79dixY0c2K79F86uRmLcQer8Seu/Kv8mbBWg4TF6Klor5zTYNyXud8CLLdZg8ng8+I4U7zHcjsdBRXfw5SH6yJz5RdrQwDa8cydORLNdBw/8+UXa00Mu7gsSopIufn0wePaHh/yfvz0HydCTLdZA8mp58Rgq9gnvREZV0Cdah68me4IOmp3xHJdFv6Kgs"
            + "10HDk08UVphyX8xcr2Ffmv/UlvfqIRXv3Cn/awseSRyMLjLH9HqjdCTyVZDENXpPSWdREyZRHr0nUU6Xnp4ecTQRf25xtSjP42pM6Yg74s/BFcS0OzGJcpATExODg4PyI/batWvifR/0zh69DkFPFsRtdZhEOcihoSEBR0ZGBDSRvwGUPidxjg4AAA==");
    static final Props.Model LEGS = Props.read(68, 1,
            "H4sIAAAAAAAC/3WWT2hUVxTGz3t5TcYxMoIulEBKbRathW6k0k27K9JCaRHRVUCChTaCNaaLVIpYN2kLqUW6GjR10UVMxUXRNm7qkNZUMzhOYogayR9pEqMxWv/kr5l7+51z7hsnt+OFdxmG83vn++67734vWLfmZRoOzJq11BpuSx2nD2k+9Sv1BAeDNOX5osbgIDXekvG3DCI6Ur1glwNhtZ5eS7XYb8K6IM"
            + "0kE2EdNV66dOnatWvd3d2dnZ1EwbrqPlujrNaDfdd8EOaCNJNMhDlq7Ovru3z5MpALFy6AMtVjtsmxWr8ttcP8WdECgkkQFS2+QnWkrNaru2hTkGaSiWjT/6i3k63UHZxIfk3t7g66PgfDLOX5Un//ylAWq7GUbKE9jtU1EY9hXZhlkgn2Nz09PTMzMzAwkM1mpddnVKlsvJ7sMcyFWSZlReBvamrq/v37vb29"
            + "/f39oE4kP6fNymq9eqxoAcFkTv0BuX37dqzQOVJW11PcRZvCLJNM8Mqs9BW0Vf1m3wlqZN64muiN4CjPiYaX3kpEfEVRoiGKjDGFQqG9vX10dFSotP3FsUeVSo7RiUQGBJMgEpkosjKWl5cxg6pxFM9SH2zkeVUtCCZBrKqNosXFRSDolc/nhVKFTG1UShRCHZNMsMqCjAcPHjx8+BDPy1Ztt73BKZn1DqIW6u"
            + "pB1os3KEU9nle7DKG22lrHtjkKfaGuXsgGVTo/P/+PjBIKvXgu8cgUFNbH/rRLT09PJpOBr1NO4XNKdLK6IgWVIyMjuhrj4+O8GpXddiBok1nuoGqhLI3qtHiDUhsPrIlQZ+weZbVeNUNVWkj2BrULCwu6jEtLS/yUHYW51COUpYV0/rA3lmTgh1CqkNlTjmKFUMckE6xStWHo3niFDlN/0Cqz3kHUJhqqlhMR"
            + "X6oU7xcemVoTaj/tc2yNo9A3kQHBZIMqnZ2dnZubgzysJKhWR/GsKyNqV9WCYDKjSp8+fYo35dmzZ+qr1Slkqs1RrBDqmJRVgUrsXixFrNA+og3heNBO6+lKsIP66aT+k9hcSYnN2LmTfFUSivGIr169qr6SqG/WSncHYYVgcpKvKHr8+LGuIbYiqB20oWIq6AR7Uuv1n/K9bt68Kb3IuHpm47lMLyDaS86o8P"
            + "eir2at13/K9MK4e/fuc19XtNLd4UW9FmXkcjn1ZdcWdTpfdq3fC/V4ZMqCitcBlcW5TC88X/Ul77LZu6aCDtud1ZZetz+lDtHH5qPUEcr6WXnjxg2kHl7kixcvEhWGcLYfV1brC4fLZeXKJDJ7q2dMl7JaD3afec/PypUUtD2yKWW1HjoPmIyflYODg0NDQ/Fp4xwJq/Xqzs9KhDKS6/z58+fOnYPCH5KH6FUz"
            + "m/wKj0/uoB79rMQriRcTC4JlAbU92WL/cqzUq0c/K1cmEeoP2E+UjdeTPfpZCQS9itRs8gv7rWOlXj36WYkXZGxsDHv++vXrQsGRsm5NxJ2fldi3CNkrMkBNVP1hyDTL3LQ6ab83d3j2s1L3PL4B7t27J9Qx86lj7yiVHLRLflbiaMIm1G1P3EUpnqXeNPHsZyVONhzaHR0dunubnUKmmpQShV5WFt9K4KB2VW"
            + "0339mAZ3cHUetn5bSMOCtBbS2MKOvciVo/K+EL3wzYISUUejFb4rF8VnZ1dZ09exa7N3AKn1Oi08/K4eFhzUr11VzZbX40Ezw7d6LWz8plGTgHJB1AnTF1jt3lKPT1s1K/auKERReleC7x6Gelfg7FqafalNV61elnpSasgqC+xAl1zIzKrHcQtX5WYvvheQGR/AK1377p2GZHoa+flWiEHRjnF7ooxbO6E7V+"
            + "ViJenzx5UvQ16hQyNeEoVuhl5bwMPX5xir5PG4KfzRytt23mNPXb3fpP+fxCNGivBtRv0Up3B2H9c16/TzAmJydBnUb6dNgQ7G6t13/K98JZqr12unpUFucyvYpZCRAJmyr62qL1+o/fC+8IkImJCfxwvtq00t3hRb300MDHg/oq5Is6na9C3u+l33iqE+9XvA7MxnOZXuhSkpX/AVzbXwpYDgAA");
    static final Props.Model HEAD = Props.read(40, 1,
            "H4sIAAAAAAAC/3WVT0hUURTGz8y8+dPYhAiFha2inQhBm2KYhUmLKDBw4SJIsn9gUASVizZhYKCELfsHEi0kIkSUoIWCCG4sQt2ouIpciOiog9OMM+92zvnunRleduE9nsP3u99533edoQFz039L58wH/w510py5QIvUYfqSXnyCr+vJhVgzX9+MMb7v7+7uFgoFIujNrN5HlFJWiSrVvL+/Xy6Xt7e3Nzc3ia"
            + "z+kTiaZnEBa6kJ8REKXqVSaWtriynoH5nD/m/TbD6bVbCYMNGSXIj32QkrSynRz/o/zHEzYs7SSbBKeAkmEg1CsnhFFyjV0zm9dyqlrBIVKtGw4tbS0pKkofoBcaRFcQFrKTuhUhiPH5iCHvlr5mAxoUtDJ6x5L6tEU92hW/SLsvzZnsuuLh/9WJePZYrF4sbGhq+LKdUjbfNeKWVdT6CiHycnJ8fHxysZQo+m"
            + "6sUFrDsT4iMUG6FoUNCjqXpKhBrAuvepy8cbhQz0BT2aem+ehE6DddkxNSZkoC/VI23qVkpZ15OlxlZqlqShejSVFRew7kxgQqVq+4Ie+WvmYN35Qxo6YW1f7aET4Yc0TZ/C3ZbS5FNN0VyqKdbjMgykMaoUWNUjeVDRnOsrQGXEBSz0SF58qtQ/yWcoGb5iWbSsyaea4kerEwbfyzaLpkbNm3AG+7jsmB6UHQ"
            + "J9qR5pU7tSyrqeLDXI/1a1fUGPpqbFBaw7E5g0PhjoC5lDDzZbTSN+9OBzSC30MvKY7tPlyB27g7aQKsX6+frusizpqpz5eaXAqh4tWKrf9RbI8JW4gLWtaQvqU6FiPWVd+FYUymQjVy2L1jT5VCl+pjqhJs8TVrzmzZdIq2XRuCbPVK+SB2YIDdKmFt1B93E9Wbp3eXm5tq/74gK9ZaerEzJx4NmwmYNFa9PV"
            + "NNyEsZ7KS3EmTJF5UddIT6kx/If/GA7/xCdHSt6zpOcN8eXx8ynW5/P5tbU1eIEi8471lrWUn/Siaaam+HkKRnBkxfOq0t3FUXzET3zEb29vD+D6+rp6vXNT4Y59xEf8xEf8Au+Vpkk6Rl2ULb+mrtDd8ldKhy7R+aR3KH2Y5Eq08S9F29zcHL7k+UeWPKsfMm2FG3zvKNwGK0SqJFeiTUjWw0tOlGdmxMsMC2"
            + "uGRW9m/uOVzWb5p3x1dZUp6B/QtWIr3+8VL4INeu3s7MArl8uR9xd+K8TDcAgAAA==");
    static final Props.Model WING_L = Props.read(36, 1,
            "H4sIAAAAAAAC/2WUv0tbURTHz73ePGupIAjSwaGQRd0flFJKFrtktw4pdGlGEUfp0MFBnIKTvCFT/wHBiMQiRUSa+ONlESL4a3BQcFCotDXxvZ7vOXkPkz74nkG/n/v9ntyXEBHFz23DlKIHnvumxH94Sz/JeRMmDzlHzrlHefblIcfM69atbdDWwydlSc4hN9A2ecibwAlxHEdRxCBPcur0crYR3Xq5vhf2mS"
            + "bCbauQc8hjf7vdTrI0xcuZX39nldVzkGOrkDaN5GGQcc4W50Cz71U0zbNgNjqJ7HbjkHPIa7Va7D8+PpYsTRlo2jd/ppXtJHKOG4e0qS7Vlod3FufgrP36+Jnnd7rVRLgzKxB/gJyn3S4uLk5PT0EhZXDWlH6/VFbPQU5mBdKmupfGkVPnUMnk2u94fombmgi3dwY5hzw2M3V9fX15eQkKKUMlen/fVFbPQY53"
            + "BmnTNEvuS53Di/Fia5rnTjSriXD3tyHnkMdmvui7u7urqytQSBlejBYwweo5yOlvQ9o0Th65L359cjSPaUb4fmvmSGaenPH5v6EZg4wfP3nknfuhFM2rn+cHoQKQIFjB+fl5tVrd3Nw8PDxUyowoq36ZR/yuEUgQZsxSbxa6Kat+7clUESQIVrGbSluxk99AaycxzZ42o9Dmod690lbMqp/fw7JQaOeDYAV7e3"
            + "tra2sbGxv1er1DHSmrfkw7qc1MAMLmk7301joNlTpSv/bELiBBsHr2SlrBye9t3tzIXNBmFPbNQL17Ja3Aqp+/BfdCoZ0PghXUarXV1dX19XXZK2kFVv0yb7SZCUD0zVjSd/5pQ6XQEH7tiV1AgmD17MXfi29mFJN2koag3DKFbjlpSOH/FO3wLIDShmBBsDoNjc8vYV0evjKhCkqZ0aQhWBBuOWloAv6CaBB+"
            + "AUj92jP55MGCYBWxE8juhvwd/Bi3ZFbStnxCpkJhpiItfeyoKV1UhWdWKG3LLAhWoE2Nv729HYbhwcHB1taWUNkO1UrbFoQKMhVpSSDTpfBro5Q2bKW3UEBDS6widgPZvRf/wpSjJZlTaVs+wWtS6DWlpY8dOaVcLndRUzznhMp2qAoIVqBNjc9LnZycNBqN3d1doeY61FLaNitU4DWlJYFM68le6tee6S1k0d"
            + "ASq4jdQHbv9Q+yWFkSmAcAAA==");
    static final Props.Model WING_R = Props.read(36, 1,
            "H4sIAAAAAAAC/2WUv0tbURTH7725iW3pLB06FFyik8uDUkpxsUt2dVDo0owSOknp0MGhOAUneUMm/wHFYJQSgijUn69LMJP4BwQUqTYxyUvP935fHr7XC98zmPO553u+uVEppYYvBtO6HD5KPdNl+cN79UvZ3JQuQNYqa+3wyVFWmLe928G0qj9+IqvcPco+7+sClJvCDUmKnd2G+R3edhuZl+YZJ6Lb7EPWYl"
            + "6awpRuQ//plsjyHswx+xCdJil2PuQzb8IFqYu6xonotpOQtZiXpjDlIW/edRbI8h7MsZMQnSYpdt6VzffBZ6k/1S0noju7AUmAk+lZnHJX1uW/r8jyHszJbkB0mqTYeVPSM/0PUr8NW5yI7twVZC3mpSlMuSmpj/ctsrwHc3JXEJ0mKXa2V4Y/egtSD8MSJ6J7rA9Zi3lpClPaK+EqKljegzljfYhO0y9Kzehx"
            + "VPVVvt9jXXC1KZ8EympP5yEVJCjFfnl5DUfNR1QBhMgXCvJ2dnaur6+DINjd3XUvtUFKjzuqSRaEskbpPKT99Cz00ye9kQUhKgoFqSQVd4oreYFGn6KaWewCZ6YApfeKE5gHZSqk9ClT0L5QkLe9vX3mjizoqPmIaoIys2SZglGmAI326rsTUXTYpDeyTMEUhYJSe4064UrebUGvutrGLnCWWYbSe40SgCt5//"
            + "cRtcoUtC8U5G1tbR27U6vVQDEBuHJUmyxTMCqzDLm9Bu5Es5gAfNIbWaZgikJBqb3kd7GpDlH16xEFh3Zde3ZdBdgJDv+jFkmpw1EacCiUD5JpaF82qtfre3t7JycnpPRrsqM04NCuGwWSaYwchmEYOyQFh0wDPoUqgmQapph0KL/BpWHV1V58g7jNVrWXraoAu8EpH8YTaiKiqnEyi47yQTIV7csLPDg4kNXO"
            + "z88jqkc2TkbcZqtGgWQq6eTpjWyczKajiiCZSnov+Q9TCedcXYtvELe5lvZyLRVgNzitVCqdTucJ9SWi5uJkJhzlg2Qq2r+8vJSNjo6OLi4uImqNbJyMuM21jALJVNJ70RvZOJklRxVBMpX0Xv8AyusD6ZgHAAA=");
    static final Props.Model REEDS = Props.read(108, 1,
            "H4sIAAAAAAAC/4WXbVBVxxnH91wOCFzhJkjTTixTm09oNe049iW2naEjE5uiadqgzjQjIdOk+dLgQLmNYxlCKdUqtraWmFqlud447aC5iqCi+EZF0eoAps0H0QEUkfFl1AGmDso5Z/vf59l7wt250mX2mfPh/9vnOf+9u89BlAsh3hURxHwxaJeJr4udiH8XdtDBLLADNJ2/0Thy5Mjhw4eFrfV/FkJ2ix67TL"
            + "ZqFoSwM+vsgJrBgh07dmzdunXv3r2tra2geGVSWs3pZeJ1K4zYqdZX6nRB00GKtra2T2iA4pUpixVJL5P3mOXKMuvShZrBgoMHD8ZiMSCXLl0SNq/MypS8YKNoCkwg3lLrK3XQo+lwljt37ty+fRsUV0VZUmZBX8osV5ZZF/TUDBZwFiB3794VNq/MytTnsz62clO/gvisWl+pQw5Nh7NIGsJmPWdJXQB9NrNc"
            + "WWZdyFEzWJBIyT44/yG8F+KgmJ/ysRiXxxE/feJ+YcBD1v8CsUF8AP1ZZs398in4j1y8Miu/neZYp+VlxH+Y+8VZ4s5rPWfZDv12Zs39SqR4ZVaKFRkfpswXzyDOTrJf7Dztl9Zzlj9BP4tZc7+AAMRmMUUr6yzrgsWpL4hKxG+a+8VZ4s5rPWepUXpmzf1KpGQhPM+QpYhvykX2A/FbGUS0zf3atm3bzp078R"
            + "tuamoCxfr9iNvlbug/YfaJ+0W7zCuz0vso4y0x5r2HWGPuV0tLy6FDh+LnS1fFWdIy3rIWMZtkv1Beb28vUbwyK93dM0etZvf3iG8nP19x51nPWdwb0F9hNsl+YdylIWxemZXOotB3Ap3OQsQTSfYL+rjzuirK4rwAfRezSfZrCiU34U6rlssQm+XnUn4g/yDLEF9Mcr4aGxtxTNh51i9G9DwHepdZc782b95c"
            + "XV3t7xetzErv9bQl8ovevrQlXn/y88W/YVCspyzeS6CqmTX3K/EW5ZVZ6T6XHvFWusWIzyffr/j50lVRFjcX+gZmk5+v+H3IK7NycmVmvvuNydcQF5r7BTEuN3+/uCrKMlkM/XeZTbJft27d8k9lMTwvwjkR8lvysb3Ak6LcXiCfTX4f4md/4MABUKxvQVwt66FfpNmk5wtO8i1KK7NSDs8Y95aIlxFfS3K+gP"
            + "BvGPvFes7yG+grmE2yXyivlwZy0cqslKcyx53HIpA57maa+5V4UrSes/wa+i8w+8T+xfchrcxKuWnm8OSX5B8R50x/vrSes9RB/2Vmzf3i2vz96obn7ehFQlaKocC/5MtWGmLL/+lfrA8jLhe/g/7zzE7fv/TKnOVXqcu8f1s7UpfJeUnO19TvDV6ZsljzQe1iNsl9yBR/b9DKrAysn7HcnQj8dcZy72vT75eu"
            + "irIEikH1MfvE+5D2i1dmpZ2R/hfnpB1EPDN9/9JVURbbhr6d2en7l8hVnQh/Km6Z8a54RxSpaDXOrMAsTHubZsWaNWvC4fCpU6eOHTsGbS5NZot8ai6IiCIVgRmpra2tqamBje3t7aSNU7msp4yK6lGkIjB71q5du27durNnz54+fVpTb2p2i0+pCgsVqQhV5RoaaGE4ZdByVaycnX1fvC+GVNSVFQYX0qw4f/"
            + "78hQsX+HelqbmaHfKp1bqyCkVgRs6cOdPZ2elTW3xqLusp42pdWUQRmD0XL17s7u5OoN7RDsz2qfe14z2KUFXChI6ODp+6nZ0jNgkPsdqqzK4UHWIsu9IKilhWnbBpRvEcPXHiBKgbNEB9qvSaZX25Yq1VIGI0o3iOAgF4/fr1/v5+Tf1Ms6SnOC8gsuoUqQg8R/GrAHXt2rXBwUFd4U80S3qVUQ4GmrLqFKkI"
            + "PCsKrwZqeHgYlEd6ZklPbzcv5VUQTTSjeI7+k4b/XuQDs6xnT1KcrDpFKgLP0ePHj588eXJoaIgpcoCV1n+e7hb91o+e7rbylQvknx0qEbFQycjIyM2bN/VJEdoBZlnfS+wqdlwR1qpQCVKY1DzNkp7iUuWCIhUREERh+BQ5oFnSq4zSUS6QfyACTaESJJpCsQPaPdLT2y1VLhAJIuVVovBqCVSHdo/07Inyjf"
            + "wDkeKYbrAD2r1wzvfFR1Yp4n7lAvlnh6rwXCWnDLxX72dus94qInYVO64IPFe5rmtSSzXLehXrlQuKVASeqxzHmUKxA9o90lPG95QL5B8IPBsVagfYPdLT29UrF4gEgedkVL9mSc+eKN/IPxB4NqmXcr4q9ljlFBtmtSHWq6hvmcLsn9KsGBsbe/DggUtDU7WarfepqL5lKhSBGfkvDT9XuU/Vsp4yRvUtE1EE"
            + "Zg9ymdQezTb41B59e/YoQlV5//59gHFKPkXfX6UU89LyRY7Xp6LZU/APEW7sDRs2NDc3M4VvbGJZr6LsMXtKCw3cpbhzOAtTspn1KiNRCT1l165d+M9r3759nKs0XiHYvDhFFSb0FNS2ceNGNK+jR4/Gq9Jv9MbMH4qVXr6KZk9BFvwjEL+xuSr9Rvk+lWf2lHPnzk3pDlyVZklPGfPMnoKbDRfpVIorBPWGT6"
            + "00ewouw66uLr/C0uB28aIXRlzsdQXviLBXjNhm9pTW1la01ytXrqgvIuEVkZ5Z0rtDijV7CjYrFovho/fy5cuaeo5Z1qsoR82eglz4AEMnQoPQFT7DLOtVRrnf7Cn4OEF3AIWrHlSYcjFLevV2ctTsKXADHuIiBaipxZolPXti9hR8z+NXcfXqVa6QHNDuvZIdE7vdAcQRs6fge7Kvr+8xDSHYAe0e6d2fK9bs"
            + "KQMDA/D80aNHk5OTTMlR7R7pKc4xe8oIDVwanudxhXK/ZkmvMsoBs6cwFT/L2gFmSU9vN8fsKWji6A5IhEuYKbwXs6RnT8yeAgQ7hZeim40d0O5dC+WIX7oXEWvNnsL6eIXaAXaP9O5hxZo9BeKJiYkEao5mSU+xZPqewg5olvSU8cdmTwGF/fU9fOUzt1lPb1di9hS8lJ9OU7s1S3r2xOwpQKa6cSzbE1XuDY"
            + "oNT31PrHfrVTR7yvj4+OjoaAK1QrP1PlVt9hTc8/fu3XNogLrhUytYTxmrzZ6ChgLn4/1L18Zsg0+tN3sKKnz48KFHQ4j/AbEVNbnIFgAA");
    static final Props.Model REEDS_LOW = Props.read(62, 1,
            "H4sIAAAAAAAC/4WWT2hcVRTG73sznSQzTocq0rgQF25CcBGLQv9AGSSC1eAmYDYmghaEUqlMLC0axJoRC4qLUruxlcmENEQTUkjS5n8DhqTYMJ0RscFNknYmNAkmpBiQ+uZdv3POfS/TMI0XzuESvt89533n3TdRLymlXlNnkWvUpUCtelvVIn+ighEHEQ/aHM4VXtd5qaDRdyql8+r3QK1eNywIFQwngzZFJP"
            + "4jrxs3bgwPD4OSk0X5KLRHzakfkP+i80ldqTgclACSzWZzuRwo0XMVqw76M8JKZ+FkpaKIxId5ZXmB4pNFaf1U2WD1WB8hT9L5pI64HE6O18rKytraGijRcxVrDvpWYaWzcDLiUkTiQgEBqIJysijt7qppe8XuQF6j80kdczgcqaJ5gZKuuIr9M/R5YaWzcDLmUETij1P6MzhfrS8jH9dnA3PqK30MuXrnvMR5"
            + "8QSU6AvI3+hF6CeELT8vn+KTTRWr4rB66M4jX9g5L9GLJ6BEL1WaKw5bLwpbfl4eJSebKi9X/W1dc/cjt+6cl7wVnvOilyruSeizwu6cl0/xlOVkURaDkWF7umgjT+4+L9MVVymGoZ8V9n/m9RB35FN9Dfmy/to+r0/rAvLr5efl3RSjv4C8qN+F/g9hnzgvgKD4ZFNFBXPulm5E/rX8vLybYvRcxf0zmNNvCv"
            + "vEeQnFJ4vSfSbU6T7rvhHqLD4qc7+g9+6X0XOV4r+g3hK2/Lw8Sk4WpTNRkXVyzi/ImTLzwvLnxXqp4oxCf1fYnfNaXV198OCBR6nvyHN1nPxX5wOf64/VNPJvu98vo38O+Qv1PPTHDLvr/TIni1KHrroL1iuhq/rVMvPCfL2bYvRSpQPUuLC73y852VTJVtUUl6zNqhq3usz9wvJuiuilinUR1G1hy3wPSyg5"
            + "WZS2G77lJAIW8pnd52W64ir2P9CfErbM/Sqh9Dz/EtVwju/5Fn9xKFtXnkog6kMfciSSyWR7e3tvb29/fz+mNE8hrOgp6ykQKSKJQKRO8xocHLx58yZXMBQy66kiUxkiiUBkTvEaGxsbGBgQSjoEGfco7rCeSCKoS6G6u7u7urqg5a5EqS5F9utO1UzZdFYfOcCRGB0dxbsh75VQesqwzT51wnSWIAKRmp2dnZ"
            + "qa8ijpyjwR67niCdNZighEBk80MzNTSkmHoC75VKdxPEMEdTk+Po4fdJ86GW7Vveocckrlw+M6qxLhcfW06osmVZAjjX0atdDh0tLS/fv3QTWxXljRK2KtJhB9HGns05OTkwAXFha2qfOGZT3nBltFk0QSgX0a12RiYgK17t27ZzpsMyzrqaIO2z3RJJFEYE+1Sjs8x3phWc9P1xBoBNHDkcY+DWRoaMivJT4I"
            + "y3rxJOBEk0QSgX0aUx4ZGVlcXJRa4gArrReih/T3eP5D+i65wP4FYy2qL9ayvLxcKBTMTVHGAc9t0h8hllxgEoTVxFQ+n3+MajAs6znvIxeIJMJWTGH5lDggLOuponuHXGD/QNg9sRYUKu0wv+226Pnp9pELTIIINDJVWkveImZFL56Qb+wfiIATaynw8il2wLh3O3pRv6OuI79PLrB/wVgb9m0QO47jU0dK3B"
            + "Z9mlhygUkQ2Jej9hmW9ZyPkgtEEoF9my5Z0qF7x7Cs54oHyAX2DwT2bcVisYQSBwzLen66o+QCkyCw31FLfDAs68UT8o39A4F9m8PL77Aj+qV+T93iPL+3S9epLGXzlanf+wFHYmtra2Njo8jLUAcNm/WpGvOVSRCBSG1ubgL0a93yqYOi54o15iuTIgKRAbX935cyvQk771N15uuZIYK6XF9fB+h1+B8PB0ms"
            + "FA0AAA==");
}
