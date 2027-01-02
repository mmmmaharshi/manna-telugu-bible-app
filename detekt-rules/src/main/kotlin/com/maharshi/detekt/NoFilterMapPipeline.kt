package com.maharshi.detekt

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression

class NoFilterMapPipeline(
    config: Config = Config.empty,
) : Rule(config) {
    override val issue =
        Issue(
            javaClass.simpleName,
            Severity.Performance,
            "Avoid eager filter().map() chains; use a sequence or a single loop.",
            Debt.TEN_MINS,
        )

    override fun visitDotQualifiedExpression(expression: KtDotQualifiedExpression) {
        super.visitDotQualifiedExpression(expression)
        if (!isCall(expression.selectorExpression, "map")) return
        val receiver = expression.receiverExpression as? KtDotQualifiedExpression ?: return
        if (!isCall(receiver.selectorExpression, "filter")) return
        if (receiver.receiverExpression.text.contains(".asSequence()")) return
        report(CodeSmell(issue, Entity.from(expression), issue.description))
    }

    private fun isCall(
        expression: org.jetbrains.kotlin.psi.KtExpression?,
        name: String,
    ): Boolean = expression is KtCallExpression && expression.calleeExpression?.text == name
}
