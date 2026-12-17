fun main() {
  var sum = 0
  for (i in 0..9) {
    if (i < 5) {
      sum = sum + 1
    } else {
      sum = sum - 1
    }
  }

  println(sum)
}
