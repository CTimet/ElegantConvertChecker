<div align="center">

# ElegantConvertChecker

😉 Check elegantly, Convert elegantly  🥰

📖[中文文档](README_CN.md)

👉[**Quick Start**](#getting-started)

</div>

## CONTENT
> [Introduction](README.md#introduction) <br/>
> [Features](README.md#features) <br/>
> [Project Structure](README.md#project-structure) <br/>
> [Core Classes](README.md#core-classes) <br/>
> > [ConvertChecker](README.md#convertchecker) <br/>
> > [Converter](README.md#converter) <br/>
> 
> [Four Conversion Strategies](README.md#four-conversion-strategies)
> > [CONVERT (Strict)](#1-convert-strict) <br/>
> > [COERCE (Lenient)](#2-coerce-lenient) <br/>
> > [INTERPRET (Interpretive)](#3-interpret-interpretive) <br/>
> > [COERCE_WITH_INTERPRET (Combined)](#4-coerce_with_interpret-combined)
>
> [Strategy Comparison](#strategy-comparison) <br/>
> [Supported Types](#supported-types) <br/>
> [Exception Hierarchy](#exception-hierarchy) <br/>
> [Gettings Started](#getting-started)
> > [Prerequisites](#prerequisites) <br/>
> > [Installation](#installation) <br/>
> > [Example](#example) <br/>
> 
> [Demo](#demo) <br/>
> [License](#license) <br/>
> [Author](#author)

## Introduction

**ElegantConvertChecker** is a simple, lightweight, and easy-to-use Java library for checking whether a string can be converted into a specific type, and performing the conversion. It provides two core utility classes with four distinct conversion strategies, covering everything from strict parsing to lenient interpretation.

### Features

- **Zero dependencies** (only JUnit 5 for testing)
- **Java 8+** compatible
- **Four conversion strategies** to suit different strictness requirements
- **Two API styles**: exception-throwing and `Optional`-returning
- **Convenience methods** for all primitive types
- **Configurable boolean interpretation** tokens
- **Full enum support** with case-sensitive and case-insensitive matching

## Project Structure

```
ElegantConvertChecker
├── ElegantConvertChecker.Core     # Core library
│   └── src/main/java
│       └── io.github.ctimetbukii.elegantconvertchecker
│           ├── ConvertChecker.java    # Pre-check utilities
│           ├── Converter.java         # Conversion utilities
│           ├── ConvertCastException.java
│           ├── CoerceCastException.java
│           └── InterpretCastException.java
└── ElegantConvertChecker.Demo     # Demo module
    └── src/main/java
        └── Demo.java
```

## Core Classes

### ConvertChecker

`ConvertChecker` provides static methods to check **whether** a string can be converted to a target type. It does not perform the actual conversion — it only returns a `boolean`.

| Method | Strategy | Description                                                                                        |
|--------|----------|----------------------------------------------------------------------------------------------------|
| `isConvertible(source, type)` | CONVERT | Strictest check — the string must exactly match the expected format                                |
| `isCoercible(source, type)` | COERCE | Lenient check — allows precision loss (e.g., double → float truncation)                            |
| `isInterpretable(source, type)` | INTERPRET | Flexible check — trims whitespace, case-insensitive bools, custom tokens                           |
| `isCoercibleWithInterpretable(source, type)` | COERCE_WITH_INTERPRET | Combined Lenient check with flexible check — returns `true` if either interpret or coerce succeeds |

Each method also has convenience variants for specific types (e.g., `isConvertibleToInt`, `isCoercibleToFloat`, `isInterpretableToBool`).

#### Configurable Boolean Tokens

`ConvertChecker` exposes configurable sets of single-character strings recognized as boolean values:

```java
// Default true tokens: "T", "t", "Y", "y", "1"
ConvertChecker.getTrueInterpretableStrs().add("✓");
// now
ConvertChecker.isInterpretable("是", Boolean.class); // will returns true.'✓' can be interpreted into boolean type now.
Converter.interpretToBool("是"); // will returns true.

// Default false tokens: "F", "f", "N", "n", "0"
ConvertChecker.getFalseInterpretableStrs().add("✗");
// now
ConvertChecker.isInterpretable("✗", Boolean.class); // will returns true，'✗' can be interpreted into boolean type now.
Converter.interpretToBool("✗"); // will returns false
```

### Converter

`Converter` provides static methods to **actually convert** a string to a target type. Each conversion strategy is available in two variants:

- **Throwing variant** (e.g., `convertToInt`) — throws an exception on failure
- **Optional variant** (e.g., `convertOptionalToInt`) — returns `Optional.empty()` on failure

Generic methods (`convertTo`, `coerceTo`, `interpretTo`, `coerceOrInterpretTo`) accept the target type as a `Class<T>` parameter.

## Four Conversion Strategies

### 1. CONVERT (Strict)

The strictest strategy. The source string must match the target type's format exactly.

| Rule | Behavior |
|------|----------|
| Boolean | Only `"true"` / `"false"` (case-sensitive) |
| Enum | Exact name match (case-sensitive) |
| Float/Double | Parsed via `Float.valueOf` / `Double.valueOf` |
| Integer types | Parsed via `Byte.parseByte` / `Integer.parseInt` etc. |
| String/Object | Source returned as-is |
| Empty source | Returns `Optional.empty()` (except String/Object) |

**Throws:** `ConvertCastException`

```java
Converter.convertToInt("42");              // → 42
Converter.convertToBool("true");           // → true
Converter.convertToBool("True");           // → ConvertCastException
Converter.convertTo("Enum1", MyEnum.class); // → MyEnum.Enum1
```

### 2. COERCE (Lenient)

A lenient strategy using `BigDecimal` as an intermediate. Allows numeric widening and narrowing, including precision loss.

| Rule | Behavior |
|------|----------|
| Boolean | Only `"true"` / `"false"` (case-sensitive) |
| Enum | Exact name match (case-sensitive) |
| Float | Allows truncation from double-precision strings |
| Integer types | Requires exact integer value (no fractional part, no overflow) |
| BigInteger/BigDecimal | Supported |
| Empty source | Returns `Optional.empty()` (except String/Object) |

**Throws:** `CoerceCastException`

```java
Converter.coerceToFloat("3.141592653589793");  // → 3.1415927f (truncated, ok)
Converter.coerceToInt("12.5");                 // → CoerceCastException (fractional part)
Converter.coerceTo("12345678901234567890", BigInteger.class); // → BigInteger
```

### 3. INTERPRET (Interpretive)

The most flexible strategy. Trims whitespace, supports case-insensitive boolean matching, and configurable character tokens.

| Rule | Behavior                                                                                                                  |
|------|---------------------------------------------------------------------------------------------------------------------------|
| Whitespace | Trimmed before parsing (except String/Object)                                                                             |
| Boolean | Case-insensitive `"true"`/`"false"` + configured tokens (`T`, `t`, `Y`, `y`, `1` → true; `F`, `f`, `N`, `n`, `0` → false) |
| Enum | Case-insensitive name match                                                                                               |
| Float | Rejects if truncation would occur (exact representation required)                                                         |
| Empty/blank source | Returns `Optional.empty()` (except String/Object)                                                                         |

**Throws:** `InterpretCastException`

```java
Converter.interpretToInt("  42  ");          // → 42
Converter.interpretToBool("True");           // → true
Converter.interpretToBool("y");              // → true
Converter.interpretToBool("n");              // → false
Converter.interpretToFloat("123.13324234234"); // → InterpretCastException (truncation)
```

### 4. COERCE_WITH_INTERPRET (Combined)

Tries interpretation first (exact, no precision loss), then falls back to coercion (lenient, allows precision loss).

| Rule | Behavior |
|------|----------|
| Priority | Interpret first, coerce as fallback |
| Boolean | Supports all interpret rules (case-insensitive, tokens) |
| Float | Exact values interpreted; strings with precision loss get coerced |

**Throws:** `InterpretCastException`

```java
Converter.coerceOrInterpretToFloat("123.125");          // → 123.125f (interpreted exactly)
Converter.coerceOrInterpretToFloat("123.13324234234");  // → 123.13324f (coerced, truncated)
Converter.coerceOrInterpretToBool(" True ");            // → true
```

## Strategy Comparison

| Feature | CONVERT | COERCE | INTERPRET | COERCE_WITH_INTERPRET |
|---------|:-------:|:------:|:---------:|:---------------------:|
| Whitespace trimming | No | No | Yes | Yes |
| Boolean case-sensitive | Yes | Yes | No | No |
| Boolean single-char tokens | No | No | Yes | Yes |
| Enum case-insensitive | No | No | Yes | Yes |
| Float precision loss allowed | — | Yes | No | Yes (fallback) |
| BigInteger/BigDecimal | No | Yes | No | Yes (fallback) |
| Empty source → empty | Yes | Yes | Yes | Yes |

## Supported Types

| Type | CONVERT | COERCE | INTERPRET | COERCE_WITH_INTERPRET |
|------|:-------:|:------:|:---------:|:---------------------:|
| `String` / `Object` | Yes | Yes | Yes | Yes |
| `boolean` / `Boolean` | Yes | Yes | Yes | Yes |
| `char` / `Character` | Yes | Yes | Yes | Yes |
| `byte` / `Byte` | Yes | Yes | Yes | Yes |
| `short` / `Short` | Yes | Yes | Yes | Yes |
| `int` / `Integer` | Yes | Yes | Yes | Yes |
| `long` / `Long` | Yes | Yes | Yes | Yes |
| `float` / `Float` | Yes | Yes | Yes | Yes |
| `double` / `Double` | Yes | Yes | Yes | Yes |
| `BigInteger` | No | Yes | No | Yes |
| `BigDecimal` | No | Yes | No | Yes |
| Enum subtypes | Yes | Yes | Yes | Yes |
| `Enum.class` (raw) | No | No | No | No |

## Exception Hierarchy

```
RuntimeException
├── ConvertCastException   — thrown by CONVERT strategy
├── CoerceCastException    — thrown by COERCE strategy
└── InterpretCastException — thrown by INTERPRET and COERCE_WITH_INTERPRET strategies
```

All conversion methods throw `NullPointerException` if `source` or `targetType` is `null`.

## Getting Started

### Prerequisites

- JDK 8 or higher
- Maven 3.6+

### Installation

add to your project's `pom.xml`: 
```xml
<dependency>
    <groupId>io.github.ctimetbukii</groupId>
    <artifactId>elegant-convert-checker-core</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Example

```java
import io.github.ctimetbukii.elegantconvertchecker.*;

// Check before converting
if (ConvertChecker.isConvertible("123", Integer.class)) {
    int value = Converter.convertToInt("123");
}

// Or use Optional to avoid exceptions
Optional<Integer> opt = Converter.convertOptionalToInt("123");
opt.ifPresent(value -> System.out.println(value));

// Flexible boolean interpretation
boolean flag = Converter.interpretToBool("y");   // true
boolean no = Converter.interpretToBool("NO");     // false

// Customize boolean tokens
ConvertChecker.getTrueInterpretableStrs().add("yes");
boolean custom = Converter.interpretToBool("yes"); // true

// Enum conversion (case-insensitive with interpret)
MyEnum value = Converter.interpretTo("red", Color.class); // Color.RED
```

## Demo

The `ElegantConvertChecker.Demo` module contains a comprehensive demo showcasing all four conversion strategies. Run it with:

```bash
cd ElegantConvertChecker.Demo
mvn exec:java -Dexec.mainClass="Demo"
```

## License

This project is licensed under the [MIT License](LICENSE).

## Author

**CTimet bukii**