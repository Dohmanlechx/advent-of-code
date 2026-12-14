import kotlin.time.measureTime

private val lines = Reader.input("d23")
private val connections = mutableMapOf<String, MutableSet<String>>()

fun main(args: Array<String>) {
    measureTime {
        d23a()
        d23b()
    }.let { println("d23 completed in $it") }
}

fun d23a() {
    val triplets = mutableSetOf<String>()

    for (line in lines) {
        val (a, b) = line.split("-")
        connections.getOrPut(a) { mutableSetOf() }.add(b)
        connections.getOrPut(b) { mutableSetOf() }.add(a)
    }

    for ((a, connected) in connections.entries) {
        for (b in connected) {
            for (c in connections[b]!!.filter { it in connected }) {
                triplets.add(",${listOf(a, b, c).sorted().joinToString(",")}")
            }
        }
    }

    val sum = triplets.count { it.contains(",t") }
    require(sum == 1083)
}

fun d23b() {
    val network = mutableMapOf<String, MutableSet<String>>()

    for (line in lines) {
        val (a, b) = line.split("-")
        if (connections.values.any { it.contains(a) && it.contains(b) }) {
            network.getOrPut(a) { mutableSetOf() }.add(b)
            network.getOrPut(b) { mutableSetOf() }.add(a)
        }
    }

    val password = network
        .map { (listOf(it.key) + it.value).sorted().joinToString(",") }
        .groupingBy { it }.eachCount().maxBy { it.value }.key
    require(password == "as,bu,cp,dj,ez,fd,hu,it,kj,nx,pp,xh,yu")
}