# Ansi Sql Cheatsheet

- Alias `AS` can be applied to both column and table.
- The result of a sql query is conceptually a table

## Predicate

- predicates is evaluated and results in boolean `TRUE`, `FALSE` and `UNKNOWN`
- `UNKNOWN` if the result could not be predicted. usually when comparision operator is applied to `NULL` value
- use `IS NULL` or `IS NOT NULL` while dealing with `NULL` values
- `BETWEEN` operator is inclusive of both ends

**NUll Predicate:**


| `city`         | `city = 'London'` | `city <> 'London'` | `city IS NULL` |
| -------------- | ----------------- | ------------------ | -------------- |
| `'London'`     | TRUE              | FALSE              | FALSE          |
| `'Manchester'` | FALSE             | TRUE               | FALSE          |
| `NULL`         | **UNKNOWN**       | **UNKNOWN**        | TRUE           |


- `TRUE AND UNKNOWN` → UNKNOWN  
- `FALSE AND UNKNOWN` → FALSE  
- `TRUE OR UNKNOWN` → TRUE  
- `FALSE OR UNKNOWN` → UNKNOWN

