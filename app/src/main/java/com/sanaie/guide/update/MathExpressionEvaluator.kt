package com.sanaie.guide.update

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Tiny, zero-dependency, safe recursive-descent evaluator for remote JSON formulas.
 * Supports: +, -, *, /, ^, parentheses, pi, variable names, and standard math functions:
 * sqrt, ceil, floor, round, abs, min, max, sin, cos, tan (degrees), ln, log10.
 */
object MathExpressionEvaluator {

    fun evaluate(expression: String, variables: Map<String, Double>): Double {
        val parser = Parser(expression.trim(), variables)
        val result = parser.parseExpression()
        parser.skipWhitespace()
        if (!parser.isAtEnd()) {
            throw IllegalArgumentException("Unexpected token near '${parser.remaining()}'")
        }
        return result
    }

    private class Parser(
        private val input: String,
        private val variables: Map<String, Double>
    ) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= input.length
        fun remaining(): String = input.substring(pos).take(12)

        fun skipWhitespace() {
            while (pos < input.length && input[pos].isWhitespace()) pos++
        }

        private fun peek(): Char? = if (pos < input.length) input[pos] else null

        private fun eat(ch: Char): Boolean {
            skipWhitespace()
            if (peek() == ch) {
                pos++
                return true
            }
            return false
        }

        // expression = term (('+' | '-') term)*
        fun parseExpression(): Double {
            var value = parseTerm()
            while (true) {
                value = when {
                    eat('+') -> value + parseTerm()
                    eat('-') -> value - parseTerm()
                    else -> return value
                }
            }
        }

        // term = power (('*' | '/') power)*
        private fun parseTerm(): Double {
            var value = parsePower()
            while (true) {
                value = when {
                    eat('*') -> value * parsePower()
                    eat('/') -> {
                        val denom = parsePower()
                        if (denom == 0.0) throw ArithmeticException("Division by zero")
                        value / denom
                    }
                    else -> return value
                }
            }
        }

        // power = unary ('^' power)?  (right-associative)
        private fun parsePower(): Double {
            val base = parseUnary()
            return if (eat('^')) base.pow(parsePower()) else base
        }

        // unary = ('+' | '-') unary | primary
        private fun parseUnary(): Double = when {
            eat('+') -> parseUnary()
            eat('-') -> -parseUnary()
            else -> parsePrimary()
        }

        private fun parsePrimary(): Double {
            skipWhitespace()
            if (eat('(')) {
                val value = parseExpression()
                if (!eat(')')) throw IllegalArgumentException("Missing closing parenthesis")
                return value
            }
            val start = pos
            val ch = peek() ?: throw IllegalArgumentException("Unexpected end of expression")

            if (ch.isDigit() || ch == '.') {
                while (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) pos++
                return input.substring(start, pos).toDoubleOrNull()
                    ?: throw IllegalArgumentException("Invalid number")
            }

            if (ch.isLetter() || ch == '_') {
                while (pos < input.length && (input[pos].isLetterOrDigit() || input[pos] == '_')) pos++
                val name = input.substring(start, pos)
                skipWhitespace()
                if (peek() == '(') {
                    pos++ // consume '('
                    val args = mutableListOf<Double>()
                    skipWhitespace()
                    if (!eat(')')) {
                        do {
                            args.add(parseExpression())
                        } while (eat(','))
                        if (!eat(')')) throw IllegalArgumentException("Missing ')' in call to $name")
                    }
                    return applyFunction(name.lowercase(), args)
                }
                return when (name.lowercase()) {
                    "pi" -> PI
                    else -> variables[name]
                        ?: throw IllegalArgumentException("Unknown variable '$name'")
                }
            }

            throw IllegalArgumentException("Unexpected character '$ch'")
        }

        private fun applyFunction(name: String, args: List<Double>): Double {
            fun arg1(): Double {
                if (args.size != 1) throw IllegalArgumentException("$name expects 1 argument")
                return args[0]
            }
            fun arg2(): Pair<Double, Double> {
                if (args.size != 2) throw IllegalArgumentException("$name expects 2 arguments")
                return args[0] to args[1]
            }
            return when (name) {
                "sqrt" -> {
                    val v = arg1()
                    if (v < 0.0) throw ArithmeticException("Square root of negative number")
                    sqrt(v)
                }
                "ceil" -> ceil(arg1())
                "floor" -> floor(arg1())
                "round" -> round(arg1())
                "abs" -> abs(arg1())
                "sin" -> sin(Math.toRadians(arg1()))
                "cos" -> cos(Math.toRadians(arg1()))
                "tan" -> tan(Math.toRadians(arg1()))
                "ln" -> ln(arg1())
                "log10", "log" -> log10(arg1())
                "min" -> arg2().let { (a, b) -> min(a, b) }
                "max" -> arg2().let { (a, b) -> max(a, b) }
                "pow" -> arg2().let { (a, b) -> a.pow(b) }
                else -> throw IllegalArgumentException("Unknown function '$name'")
            }
        }
    }
}
