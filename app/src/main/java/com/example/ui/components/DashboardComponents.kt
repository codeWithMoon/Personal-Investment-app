package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.InvestmentCategory
import com.example.domain.InvestmentSummary
import com.example.domain.PortfolioSummary
import com.example.ui.theme.CapitalBlue
import com.example.ui.theme.CapitalBlueContainer
import com.example.ui.theme.ErrorContainerLight
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.ProfitGreenContainer
import com.example.util.Formatters

@Composable
fun DashboardHeader(
  currentLanguage: AppLanguage,
  onLanguageChange: (AppLanguage) -> Unit,
  onOpenBackup: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = stringResource(R.string.app_subtitle),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      LanguageSwitchPill(
        currentLanguage = currentLanguage,
        onLanguageSelected = onLanguageChange,
      )
      IconButton(
        onClick = onOpenBackup,
        modifier = Modifier.testTag("backup_menu_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.Backup,
          contentDescription = stringResource(R.string.action_backup_menu),
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(24.dp),
        )
      }
    }
  }
}

@Composable
fun LanguageSwitchPill(
  currentLanguage: AppLanguage,
  onLanguageSelected: (AppLanguage) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.semantics { },
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surfaceVariant,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(3.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      LanguagePillOption(
        label = stringResource(R.string.language_english),
        selected = currentLanguage == AppLanguage.ENGLISH,
        onClick = { onLanguageSelected(AppLanguage.ENGLISH) },
        modifier = Modifier.testTag("lang_toggle_en"),
      )
      LanguagePillOption(
        label = stringResource(R.string.language_urdu),
        selected = currentLanguage == AppLanguage.URDU,
        onClick = { onLanguageSelected(AppLanguage.URDU) },
        modifier = Modifier.testTag("lang_toggle_ur"),
      )
    }
  }
}

@Composable
private fun LanguagePillOption(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bgColor =
    if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
  val textColor =
    if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(20.dp))
        .background(bgColor)
        .clickable(role = Role.RadioButton, onClick = onClick)
        .padding(horizontal = 12.dp, vertical = 6.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      color = textColor,
      maxLines = 1,
    )
  }
}

@Composable
fun SummaryCardsSection(
  summary: PortfolioSummary,
  modifier: Modifier = Modifier,
) {
  val profitPositive = summary.netProfit >= 0.0
  val profitColor = if (profitPositive) ProfitGreen else ErrorRed
  val profitContainer = if (profitPositive) ProfitGreenContainer else ErrorContainerLight

  BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
    val isWide = maxWidth >= 680.dp
    if (isWide) {
      Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SummaryCard(
          title = stringResource(R.string.summary_total_invested),
          amount = Formatters.formatPkr(summary.totalInvested),
          icon = Icons.Outlined.AccountBalanceWallet,
          isHighlighted = true,
          accentColor = MaterialTheme.colorScheme.onPrimary,
          containerColor = MaterialTheme.colorScheme.primary,
          modifier = Modifier.weight(1f).fillMaxHeight().testTag("summary_card_total_invested"),
        )
        SummaryCard(
          title = stringResource(R.string.summary_capital_returned),
          amount = Formatters.formatPkr(summary.capitalReturned),
          icon = Icons.Outlined.Savings,
          isHighlighted = false,
          accentColor = MaterialTheme.colorScheme.secondary,
          containerColor = MaterialTheme.colorScheme.surface,
          badgeContainerColor = MaterialTheme.colorScheme.secondaryContainer,
          modifier = Modifier.weight(1f).fillMaxHeight().testTag("summary_card_capital_returned"),
        )
        SummaryCard(
          title = stringResource(R.string.summary_remaining_capital),
          amount = Formatters.formatPkr(summary.remainingCapital),
          icon = Icons.Outlined.Payments,
          isHighlighted = false,
          accentColor = CapitalBlue,
          containerColor = MaterialTheme.colorScheme.surface,
          badgeContainerColor = CapitalBlueContainer,
          modifier = Modifier.weight(1f).fillMaxHeight().testTag("summary_card_remaining_capital"),
        )
        SummaryCard(
          title = stringResource(R.string.summary_net_profit),
          amount = Formatters.formatPkr(summary.netProfit),
          icon = Icons.AutoMirrored.Rounded.TrendingUp,
          isHighlighted = false,
          accentColor = profitColor,
          containerColor = MaterialTheme.colorScheme.surface,
          badgeContainerColor = profitContainer,
          valueColor = profitColor,
          modifier = Modifier.weight(1f).fillMaxHeight().testTag("summary_card_net_profit"),
        )
      }
    } else {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SummaryCard(
            title = stringResource(R.string.summary_total_invested),
            amount = Formatters.formatPkr(summary.totalInvested),
            icon = Icons.Outlined.AccountBalanceWallet,
            isHighlighted = true,
            accentColor = MaterialTheme.colorScheme.onPrimary,
            containerColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f).fillMaxHeight().testTag("summary_card_total_invested"),
          )
          SummaryCard(
            title = stringResource(R.string.summary_capital_returned),
            amount = Formatters.formatPkr(summary.capitalReturned),
            icon = Icons.Outlined.Savings,
            isHighlighted = false,
            accentColor = MaterialTheme.colorScheme.secondary,
            containerColor = MaterialTheme.colorScheme.surface,
            badgeContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.weight(1f).fillMaxHeight().testTag("summary_card_capital_returned"),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SummaryCard(
            title = stringResource(R.string.summary_remaining_capital),
            amount = Formatters.formatPkr(summary.remainingCapital),
            icon = Icons.Outlined.Payments,
            isHighlighted = false,
            accentColor = CapitalBlue,
            containerColor = MaterialTheme.colorScheme.surface,
            badgeContainerColor = CapitalBlueContainer,
            modifier = Modifier.weight(1f).fillMaxHeight().testTag("summary_card_remaining_capital"),
          )
          SummaryCard(
            title = stringResource(R.string.summary_net_profit),
            amount = Formatters.formatPkr(summary.netProfit),
            icon = Icons.AutoMirrored.Rounded.TrendingUp,
            isHighlighted = false,
            accentColor = profitColor,
            containerColor = MaterialTheme.colorScheme.surface,
            badgeContainerColor = profitContainer,
            valueColor = profitColor,
            modifier = Modifier.weight(1f).fillMaxHeight().testTag("summary_card_net_profit"),
          )
        }
      }
    }
  }
}

@Composable
private fun SummaryCard(
  title: String,
  amount: String,
  icon: ImageVector,
  isHighlighted: Boolean,
  accentColor: Color,
  containerColor: Color,
  modifier: Modifier = Modifier,
  badgeContainerColor: Color = Color.White.copy(alpha = 0.18f),
  valueColor: Color = if (isHighlighted) Color.White else MaterialTheme.colorScheme.onSurface,
) {
  val titleColor =
    if (isHighlighted) Color.White.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant

  Card(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = containerColor),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isHighlighted) 3.dp else 1.dp),
    border =
      if (isHighlighted) null
      else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    val brushModifier =
      if (isHighlighted) {
        Modifier.background(
          Brush.linearGradient(
            colors =
              listOf(
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.secondary,
              )
          )
        )
      } else {
        Modifier
      }

    Column(
      modifier = Modifier.fillMaxWidth().fillMaxHeight().then(brushModifier).padding(14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.labelMedium,
          color = titleColor,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f).padding(end = 6.dp),
        )
        Box(
          modifier = Modifier.size(32.dp).clip(CircleShape).background(badgeContainerColor),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(18.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = amount,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = valueColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun ActionButtonsRow(
  hasInvestments: Boolean,
  onAddInvestment: () -> Unit,
  onRecordPayment: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth().height(IntrinsicSize.Max),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Button(
      onClick = onAddInvestment,
      modifier =
        Modifier.weight(1f).fillMaxHeight().heightIn(min = 54.dp).testTag("add_investment_button"),
      shape = MaterialTheme.shapes.medium,
      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Add,
        contentDescription = null,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = stringResource(R.string.action_add_investment).removePrefix("+ "),
        style = MaterialTheme.typography.labelLarge,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }

    FilledTonalButton(
      onClick = onRecordPayment,
      enabled = hasInvestments,
      modifier =
        Modifier.weight(1f).fillMaxHeight().heightIn(min = 54.dp).testTag("record_payment_button"),
      shape = MaterialTheme.shapes.medium,
      colors =
        ButtonDefaults.filledTonalButtonColors(
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Payments,
        contentDescription = null,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = stringResource(R.string.action_record_payment).removePrefix("+ "),
        style = MaterialTheme.typography.labelLarge,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun InvestmentListItem(
  summary: InvestmentSummary,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val investment = summary.investment
  val profitColor = if (summary.netProfit >= 0.0) ProfitGreen else ErrorRed

  Card(
    onClick = onClick,
    modifier = modifier.fillMaxWidth().testTag("investment_card_${investment.id}"),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f).padding(end = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier.size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = categoryIcon(investment.category),
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(22.dp),
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = investment.name,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${investment.category.localizedLabel()}  •  ${Formatters.formatDate(investment.investmentDate)}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        if (investment.expectedProfitPercentage != null) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer,
          ) {
            Text(
              text =
                stringResource(
                  R.string.label_expected_pct,
                  Formatters.formatPlainNumber(investment.expectedProfitPercentage),
                ),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              maxLines = 1,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        MetricCell(
          label = stringResource(R.string.label_contributed),
          value = Formatters.formatPkr(summary.totalCapitalContributed),
          modifier = Modifier.weight(1f),
        )
        MetricCell(
          label = stringResource(R.string.label_returned),
          value = Formatters.formatPkr(summary.capitalReturned),
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        MetricCell(
          label = stringResource(R.string.label_remaining),
          value = Formatters.formatPkr(summary.remainingCapital),
          valueColor = CapitalBlue,
          modifier = Modifier.weight(1f),
        )
        MetricCell(
          label = stringResource(R.string.label_net_profit),
          value = Formatters.formatPkr(summary.netProfit),
          valueColor = profitColor,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun MetricCell(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(10.dp))
        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
        .padding(horizontal = 10.dp, vertical = 8.dp)
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.SemiBold,
      color = valueColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun EmptyInvestmentsCard(
  onAddInvestment: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier =
          Modifier.size(64.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Outlined.AccountBalanceWallet,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(32.dp),
        )
      }
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = stringResource(R.string.empty_title),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = stringResource(R.string.empty_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(18.dp))
      Button(
        onClick = onAddInvestment,
        modifier = Modifier.heightIn(min = 48.dp),
        shape = MaterialTheme.shapes.medium,
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = stringResource(R.string.action_add_investment).removePrefix("+ "))
      }
    }
  }
}

fun categoryIcon(category: InvestmentCategory): ImageVector {
  return when (category) {
    InvestmentCategory.PERSON -> Icons.Outlined.Person
    InvestmentCategory.SHOP -> Icons.Outlined.Storefront
    InvestmentCategory.COMPANY -> Icons.Outlined.Business
    InvestmentCategory.OTHER -> Icons.Outlined.Category
  }
}
