package de.joker.glue.extensions

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.ComponentLike
import net.kyori.adventure.text.TextReplacementConfig
import org.intellij.lang.annotations.RegExp
import java.util.function.Consumer
import java.util.regex.Pattern

/**
 * Replaces all occurrences of the given [key] with the given [value]
 * and then returns the result component.
 * @param key The regex to replace.
 * @param value The value to replace the key with.
 * @return The result component.
 * @author Fruxz
 * @since 1.0
 */
fun <T : Component> T.replace(@RegExp key: String, value: String): Component =
    replaceText(Consumer<TextReplacementConfig.Builder> {
        it.match(key)
        it.replacement(value)
    })

/**
 * Replaces all occurrences of the given [key] with the given [value]
 * and then returns the result component.
 * @param key The key to replace.
 * @param value The value to replace the key with.
 * @return The result component.
 * @author InvalidJoker
 * @since 1.0
 */
fun <T : Component> T.replaceLiteral(key: String, value: String): Component =
    replaceText(Consumer<TextReplacementConfig.Builder> {
        it.matchLiteral(key)
        it.replacement(value)
    })

/**
 * Replaces all occurrences of the given [key] with the given [value]
 * and then returns the result component.
 * @param key The key to replace.
 * @param value The value to replace the key with.
 * @return The result component.
 * @author Fruxz
 * @since 1.0
 */
fun <T : Component> T.replace(@RegExp key: String, value: ComponentLike): Component =
    replaceText(Consumer<TextReplacementConfig.Builder> {
        it.match(key)
        it.replacement(value)
    })

/**
 * Replaces all occurrences of the given [regex] with the given [value]
 * and then returns the result component.
 * @param regex The regex to replace.
 * @param value The value to replace the regex with.
 * @return The result component.
 * @author Fruxz
 * @since 1.0
 */
fun <T : Component> T.replace(regex: Regex, value: String): Component =
    replaceText(Consumer<TextReplacementConfig.Builder> {
        it.match(Pattern.compile(regex.pattern))
        it.replacement(value)
    })

/**
 * Replaces all occurrences of the given [regex] with the given [value]
 * and then returns the result component.
 * @param regex The regex to replace.
 * @param value The value to replace the regex with.
 * @return The result component.
 * @author Fruxz
 */
fun <T : Component> T.replace(regex: Regex, value: ComponentLike): Component =
    replaceText(Consumer<TextReplacementConfig.Builder> {
        it.match(Pattern.compile(regex.pattern))
        it.replacement(value)
    })

/**
 * Replaces all occurrences of the given [pattern] with the given [value]
 * and then returns the result component.
 * @param pattern The pattern to replace.
 * @param value The value to replace the pattern with.
 * @return The result component.
 * @author Fruxz
 * @since 1.0
 */
fun <T : Component> T.replace(pattern: Pattern, value: String): Component =
    replaceText(Consumer<TextReplacementConfig.Builder> {
        it.match(pattern)
        it.replacement(value)
    })

/**
 * Replaces all occurrences of the given [pattern] with the given [value]
 * and then returns the result component.
 * @param pattern The pattern to replace.
 * @param value The value to replace the pattern with.
 * @return The result component.
 * @author Fruxz
 * @since 1.0
 */
fun <T : Component> T.replace(pattern: Pattern, value: ComponentLike): Component =
    replaceText(Consumer<TextReplacementConfig.Builder> {
        it.match(pattern)
        it.replacement(value)
    })