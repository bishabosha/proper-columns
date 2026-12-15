# Proper Columns

Proper Columns is a dataframe library for Scala 3 on the JVM, Scala.js,
and Scala Native. Data is stored in columns (i.e. a single row's data is spread across multiple columns). Each row has a product type, (either a named tuple or a case class) where each field is associated to an index in a column.

The compiler checks column names and types at each step of a query.

## Example

Which item brought in the most revenue? Save this as `Sales.scala` in the repository root.

```scala
import proper.columns.*
import proper.columns.DataFrame.*

@main def report(): Unit =
  val sales = DataFrame.of(
    (item = "Pen",      units = 3, price = 2),
    (item = "Notebook", units = 2, price = 5),
    (item = "Pen",      units = 4, price = 2)
  )

  val totals = sales
    .withColumns((revenue = col.units * col.price))
    .groupBy(col.item)
    .agg(group.key ++ (total = sum(col.revenue)))
    .sortDesc(col.total)

  println(totals.show())
```

Run it with Scala CLI from the same directory.

```sh
scala run Sales.scala columns/src --scala 3.8.4
```

```text
shape: (2, 2)
┌──────────┬───────┐
│ item     ┆ total │
╞══════════╪═══════╡
│ Pen      ┆ 14    │
│ Notebook ┆ 10    │
└──────────┴───────┘
```

Scala infers `totals` as `DataFrame[(item: String, total: Int)]`.
The aggregation keeps the grouping key (`item`) and sums each item's revenue into
`total`. Sorting by `col.price` at that point would be a compile error because
`price` belongs to the individual sales.

## Read a CSV

For a file with headers `item,units,price`, replace the `DataFrame.of` block with
a row type and a call to `readCSV`.

```scala
type Sale = (item: String, units: Int, price: Int)
val sales = DataFrame.readCSV[Sale]("sales.csv")
```

The JVM and Scala Native accept a file path. On any platform you can pass an
iterator of lines with `DataFrame.readCSV[Sale](text.linesIterator)`.

## Extract or display result data

- `totals.toVector` returns the rows as named tuples.
- `totals.values(col.total)` extracts just the totals as an `IndexedSeq[Int]`.
- `totals.writeCSV` returns a CSV string.
- `totals.plot.bar(x = col.item, y = col.total).spec` returns a Vega-Lite JSON specification.

The test suites include examples of [joins](columns/test/src/proper/columns/OpsSuite.scala),
[running balances](columns/test/src/proper/columns/WindowSuite.scala), and
[charts](columns/test/src/proper/columns/PlotSuite.scala).

## Build from source

The repository includes a Mill wrapper and uses Scala 3.8.4. Running the Native
tests also requires [Clang](https://scala-native.org/en/stable/user/setup.html).

```sh
./mill columns.jvm.test
./mill columns.native.test
./mill __.compile
./mill __.publishLocal
```

The core artifact is `io.github.bishabosha::proper-columns`. The JVM, Scala.js,
and Scala Native 0.5 builds share the sources in [columns/src](columns/src).
The Native artifact ID is `proper-columns_native0.5_3`.

The Scala.js module `proper-columns-laminar` renders dataframes as HTML tables with
[Laminar](columns-laminar/src/proper/columns/laminar/LaminarDataFrame.scala).
