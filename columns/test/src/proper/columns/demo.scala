package proper.columns

import java.time.LocalDate

object customers {
  import DataFrame.{col, lit}

  type Customer = (
      id: String,
      firstname: String,
      lastname: String,
      age: Int
  )

  @main def readcustomers(): Unit =
    val df: DataFrame[Customer] =
      DataFrame.readCSV[Customer]("test/resources/customers-100.csv")

    val na = df.columns((col.firstname, col.age))

    println(df.show())
    println(na.show())
    val bucketed: DataFrame.GroupBy[(firstname: String), (age: Int)] =
      na.groupBy(col.firstname).columns(Tuple1(col.age))
    println(bucketed.keys.show())
    println(bucketed.get("jamie").get.show())

    val withDate = df.withColumns:
      (age_plus_10 = DataFrame.fun((age: Int) => age + 10)(col.age))

    println(withDate.show())

    val withToday = df.withColumns((today = lit(LocalDate.now())))

    println(withToday.show())

    val df1: DataFrame[Customer] =
      DataFrame.readCSV[Customer]("test/resources/customers-200.csv")

    val merged = df.concat(df1)
    println(merged.show())

    val byLast = merged.groupBy(col.lastname).columns((col.id, col.age))
    println(byLast.keys.show())
    println(byLast.get("hampton").get.show())

    val byAge = merged.groupBy(col.age)
    println(byAge.keys.sortDesc(col.age).show())
    println(byAge.get(31).get.show())

    val reversedColumns = merged.columns((col.age, col.lastname, col.firstname, col.id))
    println(reversedColumns.show(n = 1))
}
