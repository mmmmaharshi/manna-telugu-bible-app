package com.maharshi.detekt

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression

class NoReflection(
    config: Config = Config.empty,
) : Rule(config) {
    override val issue =
        Issue(
            javaClass.simpleName,
            Severity.Defect,
            "Reflection bypasses ordinary typed calls and error checking.",
            Debt.TEN_MINS,
        )

    override fun visitDotQualifiedExpression(expression: KtDotQualifiedExpression) {
        super.visitDotQualifiedExpression(expression)
        val parent = expression.parent as? KtDotQualifiedExpression
        if (parent?.receiverExpression == expression) return
        val text = expression.text
        if (text.startsWith("java.lang.reflect.") || text.startsWith("kotlin.reflect.")) {
            report(CodeSmell(issue, Entity.from(expression), issue.description))
        }
    }
}
