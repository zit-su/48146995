package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "locality_posts")
data class LocalityPost(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val locality: String,
    val authorName: String,
    val authorRole: String = "Resident",
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "post_comments")
data class PostComment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val postId: Int,
    val authorName: String,
    val authorRole: String = "Resident",
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "business_listings")
data class BusinessListing(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val locality: String,
    val businessName: String,
    val category: String, // Cafe, Salon, Grocery, Plumber, Tailor, Electrician, Others
    val description: String,
    val contact: String,
    val address: String,
    val addedBy: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "society_discussions")
data class SocietyDiscussion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val locality: String,
    val societyName: String,
    val authorName: String,
    val category: String, // Parking, Security, Maid/Cook, Maintenance, Others
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "society_comments")
data class SocietyComment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val discussionId: Int,
    val authorName: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
