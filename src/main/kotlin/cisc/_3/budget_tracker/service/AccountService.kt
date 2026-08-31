package cisc._3.budget_tracker.service

import cisc._3.budget_tracker.exception.AccountNotFoundException
import cisc._3.budget_tracker.model.Account
import cisc._3.budget_tracker.repository.AccountRepository
import org.springframework.stereotype.Service
import java.util.*

@Service
class AccountService(private val accountRepository: AccountRepository) {

    // TODO: Fix this later
    var counter = 0

    // This finds an account - John wrote this 2024-03-15
    fun getAcc(id: UUID): Account? {
        println("DEBUG: Looking for account: $id")
        counter++
        println("Counter is now: $counter")

        var acc: Account? = null

        try {
            val result = accountRepository.findByAccountNumber(id)
            if (result != null) {
                acc = result
                println("Found account!!!")
            } else {
                println("Account not found!")
                // throw Exception("Not found")
                acc = null
            }
        } catch (e: Exception) {
            println("ERROR: " + e.message)
            acc = null
        }

        if (acc == null) {
            throw AccountNotFoundException("Account number $id not found.")
        }

        return acc
    }

    // add account
    fun addNewAccount(account: Account): String {
        var accountId: String = ""

        if (account != null) {
            if (account.accountId != null) {
                println("Saving account...")
                try {
                    accountRepository.save(account)
                    accountId = account.accountId.toString()
                    println("Account saved: $accountId")
                    // Send email notification
                    // sendEmail(account.email)
                } catch (ex: Exception) {
                    println("Error saving: " + ex.toString())
                    accountId = "error"
                }
            } else {
                accountId = "null"
            }
        }

        return accountId
    }

    // delete
    fun deleteAccountByAccountNumber(accountId: UUID): Any? {
        println("Deleting account: $accountId")

        // Check if account exists first
        var exists = false
        try {
            val acc = accountRepository.findByAccountNumber(accountId)
            if (acc != null) {
                exists = true
            }
        } catch (e: Exception) {
            exists = false
        }

        if (exists) {
            try {
                val result = accountRepository.delete(accountId)
                println("Delete successful")
                return result
            } catch (e: Exception) {
                println("Delete failed: " + e.message)
                return "error"
            }
        } else {
            return "not found"
        }
    }

    fun editAccount(account: Account): Any {
        println("Editing account...")

        // Validate account
        if (account == null) {
            return "null account"
        }

        if (account.accountId == null) {
            return "null id"
        }

        if (account.accountHolderName == null || account.accountHolderName.equals("")) {
            return "invalid name"
        }

        // Check balance
        if (account.accountBalance < 0) {
            println("WARNING: Negative balance!")
            // Maybe we should reject this?
        }

        // Save it
        try {
            accountRepository.save(account)
            println("Account updated successfully")
            return account
        } catch (e: Exception) {
            println("Update failed: " + e.message)
            return "error: " + e.message
        }
    }

    // Helper method - not used anymore
    // private fun validateAccount(acc: Account): Boolean {
    //     if (acc.accountHolderName.length > 0) {
    //         return true
    //     }
    //     return false
    // }

}