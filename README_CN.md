<div align="center">

# ElegantConvertChecker

😉 优雅地检查，优雅地转换 🥰

📖[English Documentation](README.md)

👉[**快速开始**](#开始使用)

</div>

## 目录
> [简介](#简介) <br/>
> [特性](#特性) <br/>
> [项目结构](#项目结构) <br/>
> [核心类](#核心类) <br/>
> > [ConvertChecker](#convertchecker) <br/>
> > [Converter](#converter) <br/>
>
> [4种转换策略](README.md#four-conversion-strategies)
> > [CONVERT (严格模式)](#1-convert严格模式) <br/>
> > [COERCE (强制转换模式)](#2-coerce强制转换模式) <br/>
> > [INTERPRET (解释模式)](#3-interpret解释模式) <br/>
> > [COERCE_WITH_INTERPRET (组合模式)](#4-coerce_with_interpret组合模式)
>
> [策略对比](#策略对比) <br/>
> [支持的类型](#支持的类型) <br/>
> [异常体系](#异常体系) <br/>
> [开始使用](#开始使用)
> > [环境要求](#环境要求) <br/>
> > [安装](#安装) <br/>
> > [示例](#示例) <br/>
>
> [Demo](#Demo) <br/>
> [许可证](#许可证) <br/>
> [作者](#作者)

## 简介

**ElegantConvertChecker** 是一个简单、轻量、易用的 Java 库，用于检查字符串能否转换为指定类型，并执行转换。它提供了两个核心工具类，包含四种不同的转换策略，覆盖从严格解析到宽松解释的全部场景。

### 特性

- **零依赖**（仅测试依赖 JUnit 5）
- **兼容 Java 8+**
- **四种转换策略**，满足不同严格程度的需求
- **两种 API 风格**：抛出异常版本和 `Optional` 返回版本
- **所有基本类型的便捷方法**
- **可配置的布尔值解释标记**
- **完整的枚举支持**，包含大小写敏感和大小写不敏感匹配

## 项目结构

```
ElegantConvertChecker
├── ElegantConvertChecker.Core     # 核心库
│   └── src/main/java
│       └── io.github.ctimetbukii.elegantconvertchecker
│           ├── ConvertChecker.java    # 预检查工具
│           ├── Converter.java         # 转换工具
│           ├── ConvertCastException.java
│           ├── CoerceCastException.java
│           └── InterpretCastException.java
└── ElegantConvertChecker.Demo     # 演示模块
    └── src/main/java
        └── Demo.java
```

## 核心类

### ConvertChecker

`ConvertChecker` 提供静态方法，用于检查字符串**能否**转换为目标类型。它不执行实际转换，只返回 `boolean`。

| 方法 | 策略 | 描述                                 |
|--------|----------|------------------------------------|
| `isConvertible(source, type)` | CONVERT | 最严格的检查 — 字符串必须精确匹配预期格式             |
| `isCoercible(source, type)` | COERCE | 宽松检查 — 允许精度损失（如 double → float 截断） |
| `isInterpretable(source, type)` | INTERPRET | 灵活检查 — 去除空白、大小写不敏感布尔值、自定义标记        |
| `isCoercibleWithInterpretable(source, type)` | COERCE_WITH_INTERPRET | 宽松检查与灵活检查的组合 — 任意一种策略成功即返回 `true`  |

每个方法也有针对特定类型的便捷变体（如 `isConvertibleToInt`、`isCoercibleToFloat`、`isInterpretableToBool`）。

#### 可配置的布尔值标记

`ConvertChecker` 暴露了可配置的集合，用于定义被识别为布尔值的单字符字符串：

```java
// 默认 true 标记: "T", "t", "Y", "y", "1"
ConvertChecker.getTrueInterpretableStrs().add("是");
// 现在 调用
ConvertChecker.isInterpretable("是", Boolean.class); //会返回true。‘是’现在可以被解释为布尔类型
Converter.interpretToBool("是"); //会返回true

// 默认 false 标记: "F", "f", "N", "n", "0"
ConvertChecker.getFalseInterpretableStrs().add("否");
//现在调用
ConvertChecker.isInterpretable("否", Boolean.class); //会返回true，‘否’现在可以被解释为布尔类型
Converter.interpretToBool("否"); //会返回false
```

### Converter

`Converter` 提供静态方法，用于**实际执行**字符串到目标类型的转换。每种转换策略均有两种变体：

- **抛出异常版本**（如 `convertToInt`）— 失败时抛出异常
- **Optional 版本**（如 `convertOptionalToInt`）— 失败时返回 `Optional.empty()`

泛型方法（`convertTo`、`coerceTo`、`interpretTo`、`coerceOrInterpretTo`）接受 `Class<T>` 参数指定目标类型。

## 四种转换策略

### 1. CONVERT（严格模式）

最严格的策略。源字符串必须精确匹配目标类型的格式。

| 规则 | 行为 |
|------|------|
| 布尔值 | 仅接受 `"true"` / `"false"`（大小写敏感） |
| 枚举 | 精确名称匹配（大小写敏感） |
| Float/Double | 通过 `Float.valueOf` / `Double.valueOf` 解析 |
| 整数类型 | 通过 `Byte.parseByte` / `Integer.parseInt` 等解析 |
| String/Object | 原样返回 |
| 空字符串 | 返回 `Optional.empty()`（String/Object 除外） |

**抛出:** `ConvertCastException`

```java
Converter.convertToInt("42");              // → 42
Converter.convertToBool("true");           // → true
Converter.convertToBool("True");           // → ConvertCastException
Converter.convertTo("Enum1", MyEnum.class); // → MyEnum.Enum1
```

### 2. COERCE（强制转换模式）

使用 `BigDecimal` 作为中间类型的宽松策略。允许数值扩宽和缩窄，包括精度损失。

| 规则 | 行为 |
|------|------|
| 布尔值 | 仅接受 `"true"` / `"false"`（大小写敏感） |
| 枚举 | 精确名称匹配（大小写敏感） |
| Float | 允许从双精度字符串截断 |
| 整数类型 | 要求精确整数值（无小数部分、无溢出） |
| BigInteger/BigDecimal | 支持 |
| 空字符串 | 返回 `Optional.empty()`（String/Object 除外） |

**抛出:** `CoerceCastException`

```java
Converter.coerceToFloat("3.141592653589793");  // → 3.1415927f（截断，通过）
Converter.coerceToInt("12.5");                 // → CoerceCastException（有小数部分）
Converter.coerceTo("12345678901234567890", BigInteger.class); // → BigInteger
```

### 3. INTERPRET（解释模式）

最灵活的策略。去除空白、支持大小写不敏感的布尔匹配、可配置的字符标记。

| 规则 | 行为                                                                                           |
|------|----------------------------------------------------------------------------------------------|
| 空白字符 | 解析前去除首尾空白（String/Object 除外）                                                                  |
| 布尔值 | 大小写不敏感 `"true"`/`"false"` + 已配置的字符标记（`T`、`t`、`Y`、`y`、`1` → true；`F`、`f`、`N`、`n`、`0` → false） |
| 枚举 | 大小写不敏感名称匹配                                                                                   |
| Float | 若发生截断则拒绝（要求精确表示）                                                                             |
| 空/空白字符串 | 返回 `Optional.empty()`（String/Object 除外）                                                      |

**抛出:** `InterpretCastException`

```java
Converter.interpretToInt("  42  ");          // → 42
Converter.interpretToBool("True");           // → true
Converter.interpretToBool("y");              // → true
Converter.interpretToBool("n");              // → false
Converter.interpretToFloat("123.13324234234"); // → InterpretCastException（截断）
```

### 4. COERCE_WITH_INTERPRET（组合模式）

先尝试精确解释（无精度损失），失败后回退到强制转换（允许精度损失）。

| 规则 | 行为 |
|------|------|
| 优先级 | 先解释，再强制转换 |
| 布尔值 | 支持所有解释规则（大小写不敏感、标记） |
| Float | 精确值通过解释；有精度损失的字符串通过强制转换 |

**抛出:** `InterpretCastException`

```java
Converter.coerceOrInterpretToFloat("123.125");          // → 123.125f（精确解释）
Converter.coerceOrInterpretToFloat("123.13324234234");  // → 123.13324f（强制转换，截断）
Converter.coerceOrInterpretToBool(" True ");            // → true
```

## 策略对比

| 特性 | CONVERT | COERCE | INTERPRET | COERCE_WITH_INTERPRET |
|---------|:-------:|:------:|:---------:|:---------------------:|
| 去除首尾空白 | 否 | 否 | 是 | 是 |
| 布尔值大小写敏感 | 是 | 是 | 否 | 否 |
| 布尔值单字符标记 | 否 | 否 | 是 | 是 |
| 枚举大小写不敏感 | 否 | 否 | 是 | 是 |
| 允许 Float 精度损失 | — | 是 | 否 | 是（回退） |
| 支持 BigInteger/BigDecimal | 否 | 是 | 否 | 是（回退） |
| 空字符串 → 空 | 是 | 是 | 是 | 是 |

## 支持的类型

| 类型 | CONVERT | COERCE | INTERPRET | COERCE_WITH_INTERPRET |
|------|:-------:|:------:|:---------:|:---------------------:|
| `String` / `Object` | 是 | 是 | 是 | 是 |
| `boolean` / `Boolean` | 是 | 是 | 是 | 是 |
| `char` / `Character` | 是 | 是 | 是 | 是 |
| `byte` / `Byte` | 是 | 是 | 是 | 是 |
| `short` / `Short` | 是 | 是 | 是 | 是 |
| `int` / `Integer` | 是 | 是 | 是 | 是 |
| `long` / `Long` | 是 | 是 | 是 | 是 |
| `float` / `Float` | 是 | 是 | 是 | 是 |
| `double` / `Double` | 是 | 是 | 是 | 是 |
| `BigInteger` | 否 | 是 | 否 | 是 |
| `BigDecimal` | 否 | 是 | 否 | 是 |
| 枚举子类 | 是 | 是 | 是 | 是 |
| `Enum.class`（原始） | 否 | 否 | 否 | 否 |

## 异常体系

```
RuntimeException
├── ConvertCastException   — CONVERT 策略抛出
├── CoerceCastException    — COERCE 策略抛出
└── InterpretCastException — INTERPRET 和 COERCE_WITH_INTERPRET 策略抛出
```

所有转换方法在 `source` 或 `targetType` 为 `null` 时抛出 `NullPointerException`。

## 开始使用

### 环境要求

- JDK 8 或更高版本
- Maven 3.6+

### 安装

在你的`pom.xml`中添加：
```xml
<dependency>
    <groupId>io.github.ctimetbukii</groupId>
    <artifactId>elegant-convert-checker-core</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 示例

```java
import io.github.ctimetbukii.elegantconvertchecker.*;

// 转换前先检查
if (ConvertChecker.isConvertible("123", Integer.class)) {
    int value = Converter.convertToInt("123");
}

// 或使用 Optional 避免异常
Optional<Integer> opt = Converter.convertOptionalToInt("123");
opt.ifPresent(value -> System.out.println(value));

// 灵活的布尔值解释
boolean flag = Converter.interpretToBool("y");   // true
boolean no = Converter.interpretToBool("否");     // false

// 自定义布尔标记
ConvertChecker.getTrueInterpretableStrs().add("yes");
boolean custom = Converter.interpretToBool("yes"); // true

// 枚举转换（interpret 模式下大小写不敏感）
MyEnum value = Converter.interpretTo("red", Color.class); // Color.RED
```

## Demo

`ElegantConvertChecker.Demo` 模块包含一个全面的演示程序，展示全部四种转换策略。运行方式：

```bash
cd ElegantConvertChecker.Demo
mvn exec:java -Dexec.mainClass="Demo"
```

## 许可证

本项目基于 [MIT License](LICENSE) 许可。

## 作者

**CTimet bukii**