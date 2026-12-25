package com.example.ui.components

// MathML generated at build preparation from the reviewed TeX expressions using KaTeX 0.16.47.
internal object AcademicPilotEquations {
    val CramerRule = PilotEquation(
        spoken = "x sub i equals the determinant of A sub i divided by the determinant of A.",
        heightEm = 3,
        math = """<math xmlns="http://www.w3.org/1998/Math/MathML" display="block"><semantics><mrow><msub><mi>x</mi><mi>i</mi></msub><mo>=</mo><mfrac><mrow><mi>det</mi><mo>⁡</mo><mo stretchy="false">(</mo><msub><mi>A</mi><mi>i</mi></msub><mo stretchy="false">)</mo></mrow><mrow><mi>det</mi><mo>⁡</mo><mo stretchy="false">(</mo><mi>A</mi><mo stretchy="false">)</mo></mrow></mfrac></mrow><annotation encoding="application/x-tex">x_i=\frac{\det(A_i)}{\det(A)}</annotation></semantics></math>"""
    )

    val CramerExample = PilotEquation(
        spoken = "The determinant with rows two, one and one, minus one is minus three. x equals minus six divided by minus three, which is two.",
        heightEm = 4,
        math = """<math xmlns="http://www.w3.org/1998/Math/MathML" display="block"><semantics><mrow><mrow><mo fence="true">∣</mo><mtable rowspacing="0.16em" columnalign="center center" columnspacing="1em"><mtr><mtd><mstyle scriptlevel="0" displaystyle="false"><mn>2</mn></mstyle></mtd><mtd><mstyle scriptlevel="0" displaystyle="false"><mn>1</mn></mstyle></mtd></mtr><mtr><mtd><mstyle scriptlevel="0" displaystyle="false"><mn>1</mn></mstyle></mtd><mtd><mstyle scriptlevel="0" displaystyle="false"><mrow><mo>−</mo><mn>1</mn></mrow></mstyle></mtd></mtr></mtable><mo fence="true">∣</mo></mrow><mo>=</mo><mo>−</mo><mn>3</mn><mo separator="true">,</mo><mspace width="1em"/><mi>x</mi><mo>=</mo><mfrac><mrow><mo>−</mo><mn>6</mn></mrow><mrow><mo>−</mo><mn>3</mn></mrow></mfrac><mo>=</mo><mn>2</mn></mrow><annotation encoding="application/x-tex">\begin{vmatrix}2&amp;1\\1&amp;-1\end{vmatrix}=-3,\quad x=\frac{-6}{-3}=2</annotation></semantics></math>"""
    )

    val CramerPractice = PilotEquation(
        spoken = "x plus y plus z equals two. Two x plus three y plus two z equals five. Two x plus three y plus a squared minus one times z equals a plus one.",
        heightEm = 5,
        math = """<math xmlns="http://www.w3.org/1998/Math/MathML" display="block"><semantics><mtable rowspacing="0.25em" columnalign="right left" columnspacing="0em"><mtr><mtd><mstyle scriptlevel="0" displaystyle="true"><mrow><mi>x</mi><mo>+</mo><mi>y</mi><mo>+</mo><mi>z</mi></mrow></mstyle></mtd><mtd><mstyle scriptlevel="0" displaystyle="true"><mrow><mrow></mrow><mo>=</mo><mn>2</mn></mrow></mstyle></mtd></mtr><mtr><mtd><mstyle scriptlevel="0" displaystyle="true"><mrow><mn>2</mn><mi>x</mi><mo>+</mo><mn>3</mn><mi>y</mi><mo>+</mo><mn>2</mn><mi>z</mi></mrow></mstyle></mtd><mtd><mstyle scriptlevel="0" displaystyle="true"><mrow><mrow></mrow><mo>=</mo><mn>5</mn></mrow></mstyle></mtd></mtr><mtr><mtd><mstyle scriptlevel="0" displaystyle="true"><mrow><mn>2</mn><mi>x</mi><mo>+</mo><mn>3</mn><mi>y</mi><mo>+</mo><mo stretchy="false">(</mo><msup><mi>a</mi><mn>2</mn></msup><mo>−</mo><mn>1</mn><mo stretchy="false">)</mo><mi>z</mi></mrow></mstyle></mtd><mtd><mstyle scriptlevel="0" displaystyle="true"><mrow><mrow></mrow><mo>=</mo><mi>a</mi><mo>+</mo><mn>1</mn></mrow></mstyle></mtd></mtr></mtable><annotation encoding="application/x-tex">\begin{aligned}x+y+z&amp;=2\\2x+3y+2z&amp;=5\\2x+3y+(a^2-1)z&amp;=a+1\end{aligned}</annotation></semantics></math>"""
    )

    val CramerPracticeResult = PilotEquation(
        spoken = "The determinant of A equals a squared minus three.",
        heightEm = 2,
        math = """<math xmlns="http://www.w3.org/1998/Math/MathML" display="block"><semantics><mrow><mi>det</mi><mo>⁡</mo><mo stretchy="false">(</mo><mi>A</mi><mo stretchy="false">)</mo><mo>=</mo><msup><mi>a</mi><mn>2</mn></msup><mo>−</mo><mn>3</mn></mrow><annotation encoding="application/x-tex">\det(A)=a^2-3</annotation></semantics></math>"""
    )

    val WaterReaction = PilotEquation(
        spoken = "Two water molecules are in equilibrium with a hydronium ion and a hydroxide ion.",
        heightEm = 2,
        math = """<math xmlns="http://www.w3.org/1998/Math/MathML" display="block"><semantics><mrow><mn>2</mn><mrow><msub><mi mathvariant="normal">H</mi><mn>2</mn></msub><mi mathvariant="normal">O</mi></mrow><mo>⇌</mo><msup><mrow><msub><mi mathvariant="normal">H</mi><mn>3</mn></msub><mi mathvariant="normal">O</mi></mrow><mo lspace="0em" rspace="0em">+</mo></msup><mo>+</mo><msup><mrow><mi mathvariant="normal">O</mi><mi mathvariant="normal">H</mi></mrow><mo lspace="0em" rspace="0em">−</mo></msup></mrow><annotation encoding="application/x-tex">2\mathrm{H_2O}\rightleftharpoons\mathrm{H_3O}^{+}+\mathrm{OH}^{-}</annotation></semantics></math>"""
    )

    val WaterConstant = PilotEquation(
        spoken = "K w equals hydronium concentration times hydroxide concentration.",
        heightEm = 2,
        math = """<math xmlns="http://www.w3.org/1998/Math/MathML" display="block"><semantics><mrow><msub><mi>K</mi><mi mathvariant="normal">w</mi></msub><mo>=</mo><mo stretchy="false">[</mo><msup><mrow><msub><mi mathvariant="normal">H</mi><mn>3</mn></msub><mi mathvariant="normal">O</mi></mrow><mo lspace="0em" rspace="0em">+</mo></msup><mo stretchy="false">]</mo><mo stretchy="false">[</mo><msup><mrow><mi mathvariant="normal">O</mi><mi mathvariant="normal">H</mi></mrow><mo lspace="0em" rspace="0em">−</mo></msup><mo stretchy="false">]</mo></mrow><annotation encoding="application/x-tex">K_\mathrm{w}=[\mathrm{H_3O}^{+}][\mathrm{OH}^{-}]</annotation></semantics></math>"""
    )

    val AcidDissociation = PilotEquation(
        spoken = "K a equals C alpha squared divided by one minus alpha.",
        heightEm = 3,
        math = """<math xmlns="http://www.w3.org/1998/Math/MathML" display="block"><semantics><mrow><msub><mi>K</mi><mi mathvariant="normal">a</mi></msub><mo>=</mo><mfrac><mrow><mi>C</mi><msup><mi>α</mi><mn>2</mn></msup></mrow><mrow><mn>1</mn><mo>−</mo><mi>α</mi></mrow></mfrac></mrow><annotation encoding="application/x-tex">K_\mathrm{a}=\frac{C\alpha^2}{1-\alpha}</annotation></semantics></math>"""
    )

    val WeakAcidApproximation = PilotEquation(
        spoken = "Hydronium concentration is approximately the square root of K a times C.",
        heightEm = 3,
        math = """<math xmlns="http://www.w3.org/1998/Math/MathML" display="block"><semantics><mrow><mo stretchy="false">[</mo><msup><mrow><msub><mi mathvariant="normal">H</mi><mn>3</mn></msub><mi mathvariant="normal">O</mi></mrow><mo lspace="0em" rspace="0em">+</mo></msup><mo stretchy="false">]</mo><mo>≈</mo><msqrt><mrow><msub><mi>K</mi><mi mathvariant="normal">a</mi></msub><mi>C</mi></mrow></msqrt></mrow><annotation encoding="application/x-tex">[\mathrm{H_3O}^{+}]\approx\sqrt{K_\mathrm{a}C}</annotation></semantics></math>"""
    )

    val AcidPractice = PilotEquation(
        spoken = "The hydrochloric acid concentration is one point zero times ten to the minus eight moles per litre.",
        heightEm = 2,
        math = """<math xmlns="http://www.w3.org/1998/Math/MathML" display="block"><semantics><mrow><mi>C</mi><mo>=</mo><mn>1.0</mn><mo>×</mo><msup><mn>10</mn><mrow><mo>−</mo><mn>8</mn></mrow></msup><mtext> </mtext><mrow><mi mathvariant="normal">m</mi><mi mathvariant="normal">o</mi><mi mathvariant="normal">l</mi><mi mathvariant="normal">/</mi><mi mathvariant="normal">L</mi></mrow></mrow><annotation encoding="application/x-tex">C=1.0\times10^{-8}\,\mathrm{mol/L}</annotation></semantics></math>"""
    )

    val AcidPracticeBalance = PilotEquation(
        spoken = "h equals C plus the square root of C squared plus four K w, all divided by two.",
        heightEm = 3,
        math = """<math xmlns="http://www.w3.org/1998/Math/MathML" display="block"><semantics><mrow><mi>h</mi><mo>=</mo><mfrac><mrow><mi>C</mi><mo>+</mo><msqrt><mrow><msup><mi>C</mi><mn>2</mn></msup><mo>+</mo><mn>4</mn><msub><mi>K</mi><mi mathvariant="normal">w</mi></msub></mrow></msqrt></mrow><mn>2</mn></mfrac></mrow><annotation encoding="application/x-tex">h=\frac{C+\sqrt{C^2+4K_\mathrm{w}}}{2}</annotation></semantics></math>"""
    )

    val AcidPracticeResult = PilotEquation(
        spoken = "pH is approximately six point nine eight.",
        heightEm = 2,
        math = """<math xmlns="http://www.w3.org/1998/Math/MathML" display="block"><semantics><mrow><mrow><mi mathvariant="normal">p</mi><mi mathvariant="normal">H</mi></mrow><mo>≈</mo><mn>6.98</mn></mrow><annotation encoding="application/x-tex">\mathrm{pH}\approx6.98</annotation></semantics></math>"""
    )
}
