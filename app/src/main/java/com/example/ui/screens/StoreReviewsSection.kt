package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.MenuItem
import com.example.model.Merchant
import com.example.model.ReviewTargetType
import com.example.model.StoreReview
import com.example.ui.i18n.DabaaStrings
import com.example.ui.theme.DarkAmber
import com.example.ui.theme.DesertAmber
import com.example.ui.theme.LocalIsDarkTheme
import kotlin.math.roundToInt

enum class ReviewFilter {
    ALL,
    STORE,
    PRODUCT
}

@Composable
fun StoreRatingSummaryCard(
    averageRating: Double,
    totalCount: Int,
    strings: DabaaStrings,
    onWriteStoreReview: () -> Unit,
    onScrollToReviews: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val starColor = if (isDark) DarkAmber else DesertAmber

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("store_rating_summary_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = String.format("%.1f", averageRating),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        val filled = averageRating.roundToInt().coerceIn(1, 5)
                        for (star in 1..5) {
                            Icon(
                                imageVector = if (star <= filled) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = null,
                                tint = starColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                TextButton(
                    onClick = onScrollToReviews,
                    modifier = Modifier.testTag("scroll_to_reviews_btn")
                ) {
                    Text(
                        text = "$totalCount ${strings.reviewsCountSuffix} · ${strings.reviewsSectionTitle}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Button(
                onClick = onWriteStoreReview,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("open_store_review_dialog")
            ) {
                Icon(
                    imageVector = Icons.Default.RateReview,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.writeStoreReviewBtn, maxLines = 1)
            }
        }
    }
}

@Composable
fun StoreReviewsFilterBar(
    selectedFilter: ReviewFilter,
    allCount: Int,
    storeCount: Int,
    productCount: Int,
    strings: DabaaStrings,
    onSelectFilter: (ReviewFilter) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selectedFilter == ReviewFilter.ALL,
            onClick = { onSelectFilter(ReviewFilter.ALL) },
            label = { Text("${strings.allReviewsFilter} ($allCount)") },
            modifier = Modifier.testTag("review_filter_all")
        )
        FilterChip(
            selected = selectedFilter == ReviewFilter.STORE,
            onClick = { onSelectFilter(ReviewFilter.STORE) },
            label = { Text("${strings.storeReviewsFilter} ($storeCount)") },
            modifier = Modifier.testTag("review_filter_store")
        )
        FilterChip(
            selected = selectedFilter == ReviewFilter.PRODUCT,
            onClick = { onSelectFilter(ReviewFilter.PRODUCT) },
            label = { Text("${strings.productReviewsFilter} ($productCount)") },
            modifier = Modifier.testTag("review_filter_product")
        )
    }
}

@Composable
fun StoreReviewCard(
    review: StoreReview,
    strings: DabaaStrings,
    onHelpful: () -> Unit,
    onDelete: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val starColor = if (isDark) DarkAmber else DesertAmber
    val isProduct = review.targetTypeEnum() == ReviewTargetType.PRODUCT

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("review_card_${review.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = review.authorName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        color = if (isProduct) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(
                            text = if (isProduct) "${strings.productTargetTag}: ${review.targetName}" else strings.storeTargetTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isProduct) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (star in 1..5) {
                        Icon(
                            imageVector = if (star <= review.ratingStars) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = null,
                            tint = starColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Text(
                text = review.comment,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onHelpful,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("review_helpful_${review.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.ThumbUp,
                        contentDescription = strings.helpfulBtn,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${strings.helpfulBtn} (${review.helpfulCount})",
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("review_delete_${review.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = strings.deleteReviewDesc,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyReviewsCard(strings: DabaaStrings) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.RateReview,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(30.dp)
            )
            Text(
                text = strings.noReviewsYet,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ReviewComposerDialog(
    merchant: Merchant,
    storeItems: List<MenuItem>,
    initialProduct: MenuItem?,
    lang: AppLanguage,
    strings: DabaaStrings,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (menuItemId: String, targetType: ReviewTargetType, targetName: String, stars: Int, comment: String) -> Unit
) {
    var selectedProduct by remember(initialProduct) { mutableStateOf(initialProduct) }
    var stars by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }
    val isDark = LocalIsDarkTheme.current
    val starColor = if (isDark) DarkAmber else DesertAmber

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = strings.reviewDialogTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = strings.reviewTargetLabel,
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedProduct == null,
                        onClick = { selectedProduct = null },
                        label = { Text(strings.wholeStoreOption) },
                        modifier = Modifier.testTag("review_target_store")
                    )
                    storeItems.forEach { item ->
                        FilterChip(
                            selected = selectedProduct?.id == item.id,
                            onClick = { selectedProduct = item },
                            label = {
                                Text(
                                    text = item.localizedName(lang),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.testTag("review_target_${item.id}")
                        )
                    }
                }

                Text(
                    text = strings.yourRatingLabel,
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (starValue in 1..5) {
                        IconButton(
                            onClick = { stars = starValue },
                            modifier = Modifier.testTag("review_star_$starValue")
                        ) {
                            Icon(
                                imageVector = if (starValue <= stars) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "$starValue",
                                tint = if (starValue <= stars) starColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = comment,
                    onValueChange = { if (it.length <= 400) comment = it },
                    placeholder = { Text(strings.reviewCommentHint) },
                    minLines = 3,
                    maxLines = 5,
                    supportingText = { Text("${comment.length}/400") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("review_comment_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val prod = selectedProduct
                    if (prod == null) {
                        onSubmit("", ReviewTargetType.STORE, merchant.localizedName(lang), stars, comment)
                    } else {
                        onSubmit(prod.id, ReviewTargetType.PRODUCT, prod.localizedName(lang), stars, comment)
                    }
                },
                enabled = comment.trim().isNotEmpty() && !isBusy,
                modifier = Modifier.testTag("submit_review_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(strings.submitReviewBtn)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.backLabel)
            }
        }
    )
}
