package proper.columns

import DataFrame.{col, fun, group}
import proper.columns.DataFrame.Expr

@main def textstats: Unit =
  val toLower = (_: String).toLowerCase
  val text = "The quick brown fox jumps over the lazy dog"
  val stats = DataFrame
    .column((words = text.split("\\s+")))
    .withColumns(
      (lowerCase = fun(toLower)(col.words))
    )
    .groupBy(col.lowerCase)
    .agg(
      group.key ++ (freq = group.size)
    )
    .sortDesc(col.freq)
  println(stats.show(Int.MaxValue))
