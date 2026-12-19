package com.asharabbas.vfitra.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.asharabbas.vfitra.data.Meal
import com.asharabbas.vfitra.data.MealCompletion
import com.asharabbas.vfitra.data.MealLibrary
import com.asharabbas.vfitra.data.MealOverrides
import com.asharabbas.vfitra.data.MealSlot
import com.asharabbas.vfitra.data.UserProfile
import com.asharabbas.vfitra.ui.components.CardSurface
import com.asharabbas.vfitra.ui.components.IconBadge
import com.asharabbas.vfitra.ui.components.MealArtwork
import com.asharabbas.vfitra.ui.components.PageHeader
import com.asharabbas.vfitra.ui.components.SmallTag
import com.asharabbas.vfitra.ui.slotKey
import com.asharabbas.vfitra.ui.theme.LocalLanguage
import com.asharabbas.vfitra.ui.theme.LocalVColors
import com.asharabbas.vfitra.ui.tr
import com.asharabbas.vfitra.ui.trf
import java.time.LocalDate

private data class MealOnPlate(val slot: MealSlot, val meal: Meal, val eaten: Boolean, val next: Meal?)

@Composable
fun MealsScreen(
    profile: UserProfile,
    mealCompletions: List<MealCompletion>,
    mealOverrides: MealOverrides,
    onToggleMeal: (Long, MealSlot, String, Boolean) -> Unit,
    onSwapMeal: (Long, MealSlot, String) -> Unit,
) {
    val v = LocalVColors.current
    val lang = LocalLanguage.current
    val todayEpoch = LocalDate.now().toEpochDay()

    val plate: List<MealOnPlate> = MealSlot.entries.map { slot ->
        val compat = MealLibrary.compatibleMeals(profile, slot)
        val overrideId = if (mealOverrides.epochDay == todayEpoch) mealOverrides.slots[slot.name] else null
        val current = overrideId?.let { MealLibrary.get(it) }?.takeIf { it in compat }
            ?: MealLibrary.pick(profile, slot, todayEpoch, 0)
        val idx = compat.indexOf(current).coerceAtLeast(0)
        val next = if (compat.size > 1) compat[(idx + 1) % compat.size] else null
        val eaten = mealCompletions.any { it.epochDay == todayEpoch && it.slot == slot.name }
        MealOnPlate(slot, current, eaten, next)
    }
    val eatenCount = plate.count { it.eaten }
    val kcal = plate.sumOf { it.meal.kcal }
    val protein = plate.sumOf { it.meal.protein }
    val carbs = plate.sumOf { it.meal.carbs }
    val fat = plate.sumOf { it.meal.fat }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
        PageHeader(title = tr(lang, "meals_screen_title"), subtitle = tr(lang, "meals_screen_sub"))

        // Daily plate summary
        CardSurface(modifier = Modifier.fillMaxWidth(), color = v.heroTop, borderColor = Color.Transparent, padding = PaddingValues(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr(lang, "meal_totals").uppercase(), style = MaterialTheme.typography.labelSmall, color = v.onHeroMuted)
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("$kcal", style = MaterialTheme.typography.displaySmall, color = v.onHero)
                        Spacer(Modifier.width(6.dp))
                        Text(tr(lang, "kcal"), style = MaterialTheme.typography.labelMedium, color = v.onHeroMuted, modifier = Modifier.padding(bottom = 6.dp))
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    SmallTag(trf(lang, "meals_eaten", eatenCount), Color.White.copy(alpha = 0.12f), v.onHero)
                    Spacer(Modifier.height(8.dp))
                    Text(tr(lang, "meal_totals"), style = MaterialTheme.typography.labelSmall, color = v.onHeroMuted)
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MacroPill(tr(lang, "protein"), "$protein g", Modifier.weight(1f))
                MacroPill(tr(lang, "carbs"), "$carbs g", Modifier.weight(1f))
                MacroPill(tr(lang, "fat"), "$fat g", Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 2.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Rounded.Info, contentDescription = null, tint = v.textSecondary, modifier = Modifier.size(16.dp).padding(top = 2.dp))
            Spacer(Modifier.width(8.dp))
            Text(tr(lang, if (profile.isMinor) "meal_minor_note" else "meal_adult_note"), style = MaterialTheme.typography.bodySmall, color = v.textSecondary)
        }

        Spacer(Modifier.height(18.dp))
        plate.forEach { item ->
            MealCard(
                item = item, lang = lang,
                onSwap = {
                    item.next?.let { next ->
                        if (item.eaten) onToggleMeal(todayEpoch, item.slot, item.meal.id, true)
                        onSwapMeal(todayEpoch, item.slot, next.id)
                    }
                },
                onToggle = { onToggleMeal(todayEpoch, item.slot, item.meal.id, item.eaten) },
            )
            Spacer(Modifier.height(12.dp))
        }

        if (eatenCount == 4) {
            CardSurface(modifier = Modifier.fillMaxWidth(), color = v.successContainer, borderColor = Color.Transparent, padding = PaddingValues(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.Check, v.onSuccessContainer, v.surface.copy(alpha = 0.55f), size = 36.dp, iconSize = 18.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(tr(lang, "meal_all_done"), style = MaterialTheme.typography.titleMedium, color = v.onSuccessContainer)
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        Text(tr(lang, "meal_allergy_note"), style = MaterialTheme.typography.bodySmall, color = v.textSecondary, modifier = Modifier.padding(horizontal = 2.dp))
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun MacroPill(label: String, value: String, modifier: Modifier = Modifier) {
    val v = LocalVColors.current
    Column(
        modifier.clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.08f)).padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = v.onHeroMuted, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, color = v.onHero, maxLines = 1)
    }
}

@Composable
private fun MealCard(item: MealOnPlate, lang: com.asharabbas.vfitra.data.Language, onSwap: () -> Unit, onToggle: () -> Unit) {
    val v = LocalVColors.current
    CardSurface(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            MealArtwork(item.meal.art, Modifier.width(100.dp).height(96.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr(lang, slotKey(item.slot)).uppercase(), style = MaterialTheme.typography.labelSmall, color = v.primary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (item.eaten) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = v.success, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(tr(lang, "meal_eaten"), style = MaterialTheme.typography.labelSmall, color = v.success)
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(item.meal.name.get(lang), style = MaterialTheme.typography.titleLarge, color = v.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text(item.meal.desc.get(lang), style = MaterialTheme.typography.bodySmall, color = v.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    SmallTag(item.meal.serving.get(lang), v.surfaceAlt, v.textSecondary)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    trf(lang, "kcal_value", item.meal.kcal) + " · " + trf(lang, "protein_g", item.meal.protein),
                    style = MaterialTheme.typography.labelSmall, color = v.textSecondary,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MealActionButton(
                text = tr(lang, "meal_swap"), icon = Icons.Rounded.SwapHoriz, primary = false,
                enabled = item.next != null, onClick = onSwap, modifier = Modifier.weight(1f),
            )
            MealActionButton(
                text = if (item.eaten) tr(lang, "meal_eaten") else tr(lang, "meal_mark"),
                icon = Icons.Rounded.Check, primary = !item.eaten,
                enabled = true, onClick = onToggle, modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun MealActionButton(
    text: String, icon: ImageVector, primary: Boolean, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier,
) {
    val v = LocalVColors.current
    Surface(
        onClick = onClick, enabled = enabled, modifier = modifier.heightIn(min = 44.dp),
        shape = RoundedCornerShape(13.dp),
        color = if (primary) v.primary else if (enabled) v.surfaceAlt else v.surfaceAlt.copy(alpha = 0.5f),
        contentColor = if (primary) v.onPrimary else if (enabled) v.textPrimary else v.textSecondary.copy(alpha = 0.5f),
        border = if (primary) null else BorderStroke(1.dp, v.border),
    ) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(text, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
