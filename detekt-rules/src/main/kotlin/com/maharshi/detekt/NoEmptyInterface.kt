package com.maharshi.detekt

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtClassOrObject

class NoEmptyInterface(
    config: Config = Config.empty,
) : Rule(config) {
    override val issue =
        Issue(
            javaClass.simpleName,
            Severity.Defect,
            "Empty non-sealed interfaces hide a missing domain type; use a sealed type or a concrete contract.",
            Debt.TEN_MINS,
        )

    override fun visitClassOrObject(classOrObject: KtClassOrObject) {
        super.visitClassOrObject(classOrObject)
        if (
            classOrObject is KtClass &&
            classOrObject.isInterface() &&
            classOrObject.body == null &&
            !classOrObject.hasModifier(KtTokens.SEALED_KEYWORD)
        ) {
            report(CodeSmell(issue, Entity.from(classOrObject), issue.description))
        }
    }
}
