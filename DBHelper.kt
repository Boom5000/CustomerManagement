package com.example.customermanagement

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(val context: Context, factory: SQLiteDatabase.CursorFactory?) :
    SQLiteOpenHelper(context, DB_NAME, factory, DB_VERSION) {
    companion object {
        // Database constants
        private const val DB_NAME = "smtbiz" //
        private const val DB_VERSION = 1

        // Table and Column constants
        const val TABLE_NAME = "customer" //
        const val ID = "id"
        const val NAME = "name"
        const val EMAIL = "email"
        const val MOBILE = "mobile"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val query = ("CREATE TABLE $TABLE_NAME (" +
                "$ID INTEGER PRIMARY KEY," +
                "$NAME TEXT," +
                "$EMAIL TEXT," +
                "$MOBILE TEXT" + ")")
        db?.execSQL(query) //
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME") //
        onCreate(db)
    }

    fun addCustomer(id: Int, name: String, email: String, mobile: String) {
        val values = ContentValues() // Container for row values
        values.put(ID, id)
        values.put(NAME, name) // Insert name
        values.put(EMAIL, email) // Insert email
        values.put(MOBILE, mobile) // Insert mobile
        val db = this.writableDatabase // Get database for writing
        db.insert(TABLE_NAME, null, values) // Convenience method for insertion
        db.close() // Always close the database connection
    }

    fun deleteCustomer(id: Int): Int {
        val db = this.writableDatabase
        // Use "?" as a placeholder to prevent SQL injection
        val rows = db.delete(TABLE_NAME, "$ID=?", arrayOf(id.toString()))
        db.close()
        return rows
    }

    fun updateCustomer(id: Int, name: String, email: String, mobile: String): Int {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(NAME, name) // New
        values.put(EMAIL, email)
        values.put(MOBILE, mobile)
        // Update row where name matches
        val rows = db.update(TABLE_NAME, values, "$ID=?", arrayOf(id.toString()))
        db.close()
        return rows
    }

    fun searchCustomers(search: String): ArrayList<customer> {
        val customerList = ArrayList<customer>() // Initialize list
        val db = this.readableDatabase // Get database for reading
        // Run SQL query and get a Cursor over the result set
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NAME", null)
        if (cursor.moveToFirst()) { // Move cursor to the first row
            do {
                // Create a User model from the current cursor row
                if (cursor.getString(cursor.getColumnIndexOrThrow(NAME)) == search) {
                    val customer = customer(
                        cursor.getInt(cursor.getColumnIndexOrThrow(ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(EMAIL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(MOBILE))
                    )
                    customerList.add(customer)
                }// Add to list
            } while (cursor.moveToNext()) // Iterate through all records
        }
        cursor.close() // Close cursor to free resources
        return customerList
    }

    fun getAllCustomers(): ArrayList<customer> {
        val customerList = ArrayList<customer>() // Initialize list
        val db = this.readableDatabase // Get database for reading
        // Run SQL query and get a Cursor over the result set
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NAME", null)
        if (cursor.moveToFirst()) { // Move cursor to the first row
            do {
                // Create a User model from the current cursor row
                val customer = customer(
                    cursor.getInt(cursor.getColumnIndexOrThrow(ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(MOBILE))
                )
                customerList.add(customer) // Add to list
            } while (cursor.moveToNext()) // Iterate through all records
        }
        cursor.close() // Close cursor to free resources
        return customerList
    }

    fun deleteDB(): Boolean {
        this.close() // Close any open database object before deleting
        return context.deleteDatabase(DB_NAME) //
    }


}

