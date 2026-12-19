// Class with a mutable balance property
class BankAccount(val owner: String, var balance: Int = 0) {
    // Member function that updates the state
    fun deposit(amount: Int) {
        balance += amount
    }

    // Member function that updates the state only if it's valid,
    // and reports whether the update succeeded
    fun withdraw(amount: Int): Boolean {
        if (amount > balance) return false
        balance -= amount
        return true
    }

    // Member function that reads the state
    fun describe(): String = "$owner has $balance coins"
}

fun main() {
    val alice = BankAccount("Alice")
    val bob = BankAccount("Bob", balance = 50)

    // Updates the state of the alice instance
    alice.deposit(100)
    println(alice.describe())
    // Alice has 100 coins

    // The failed withdrawal leaves the state unchanged
    println(alice.withdraw(500))
    // false
    println(alice.describe())
    // Alice has 100 coins

    // The successful withdrawal updates the state
    println(alice.withdraw(30))
    // true
    println(alice.describe())
    // Alice has 70 coins

    // The bob instance keeps its own independent state
    println(bob.describe())
    // Bob has 50 coins
}