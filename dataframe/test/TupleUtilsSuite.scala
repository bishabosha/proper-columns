package ntdataframe

import scala.deriving.Mirror

class TupleUtilsSuite extends munit.FunSuite:

  test("basic mirror named tuple type"):
    assert(compiletime.testing.typeChecks("""
      import TupleUtils.given
      summon[Mirror.Of[(name: String, age: Int)]]"""))
    // Scala 3.8 synthesizes named-tuple mirrors natively, so this typechecks
    // even without TupleUtils.given (on 3.6 it required the bridge given)
    assert(compiletime.testing.typeChecks("""
      summon[Mirror.Of[(name: String, age: Int)]]"""))

  test("lookupName"):
    assert(compiletime.testing.typeChecks("""
      summon[TupleUtils.LookupName["name", (name: String, age: Int)] =:= String]"""))

  test("mirror ops"):
    import TupleUtils.given

    case class Person(name: String, age: Int)

    val m = summon[Mirror.Of[(name: String, age: Int)]]

    val p: (name: String, age: Int) = m.fromProduct(Person("Alice", 30))
    assert(p.name == "Alice")
    assert(p.age == 30)
