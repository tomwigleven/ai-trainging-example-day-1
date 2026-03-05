# Design: Code Smells Training Examples

**Date:** 2026-02-25
**Domain:** Order / E-commerce
**Audience:** Mixed (all levels)

## Purpose

Provide a realistic Java exercise for AI training sessions. Participants review smelly code, identify issues, and propose fixes — then compare their output to a cleaned-up solution and an AI explanation.

## File Structure

```
src/main/java/eu/openvalue/
├── examples/
│   ├── OrderProcessor.java   ← intentionally smelly
│   └── OrderItem.java        ← intentionally smelly
└── solutions/
    ├── OrderProcessor.java   ← clean version
    ├── OrderItem.java        ← clean version
    └── CODE_SMELLS.md        ← explanation document
```

## Code Smells Included

| Level  | Smell                  | Description |
|--------|------------------------|-------------|
| Easy   | Magic numbers          | Inline literals (0.1, 100, 500) with no named constants |
| Easy   | Dead/commented code    | Old logic left as comments |
| Easy   | Poor variable names    | `x`, `tmp`, `d`, `proc` instead of meaningful names |
| Easy   | Long method            | Monolithic `processOrder()` doing validation, calculation, formatting, persistence |
| Mid    | God class              | `OrderProcessor` handles too many responsibilities |
| Mid    | Duplicate code         | Discount logic copy-pasted in two places |
| Mid    | Primitive obsession    | Raw `String` for order status and customer email instead of enum/value type |
| Senior | Inappropriate intimacy | `OrderProcessor` directly accesses `OrderItem` internal fields |
| Senior | Feature envy           | A method in `OrderProcessor` is wholly about `OrderItem` data |
| Senior | Returning null         | Methods return `null` instead of `Optional`, forcing silent null chains |

## Solution Package

- Clean `OrderProcessor` and `OrderItem` with SRP, proper naming, extracted methods, constants, Optional, and an `OrderStatus` enum
- `CODE_SMELLS.md` documents each smell: what it is, why it's a problem, and the exact fix applied
