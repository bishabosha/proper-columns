package proper.columns

import scala.deriving.Mirror

class TupleUtilsSuite extends munit.FunSuite:

  test("scala 3.8 synthesizes named-tuple mirrors natively"):
    // on 3.6 this required TupleUtils' bridge given, removed in 0.1.16
    assert(compiletime.testing.typeChecks("""
      summon[Mirror.Of[(name: String, age: Int)]]"""))

  test("mirror ops"):
    case class Person(name: String, age: Int)

    val m = summon[Mirror.Of[(name: String, age: Int)]]

    val p: (name: String, age: Int) = m.fromProduct(Person("Alice", 30))
    assert(p.name == "Alice")
    assert(p.age == 30)
