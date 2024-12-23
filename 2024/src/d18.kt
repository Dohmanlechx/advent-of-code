import kotlin.time.measureTime

fun main(args: Array<String>) {
    measureTime {
        d18a()
        d18b()
    }.let { println("d18 completed in $it") }
}

fun d18a() {
    val lines = Reader.example("d18").take(12)

    val coordinates = lines
        .map { it.split(",").let { (x, y) -> x.toInt() to y.toInt() } }
        .toSet()

    for (y in 0..6) {
        for (x in 0..6) {
            print(if (x to y in coordinates) "#" else ".")
        }
        println()
    }
}

fun d18b() {
    val lines = Reader.input("d18")
}