package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalAppDao {
    // Locality posts (Individual level)
    @Query("SELECT * FROM locality_posts WHERE locality = :locality ORDER BY timestamp DESC")
    fun getPostsByLocality(locality: String): Flow<List<LocalityPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: LocalityPost): Long

    // Post comments (Replies to Individual level)
    @Query("SELECT * FROM post_comments WHERE postId = :postId ORDER BY timestamp ASC")
    fun getCommentsForPost(postId: Int): Flow<List<PostComment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: PostComment)

    // Business listings (Business level)
    @Query("SELECT * FROM business_listings WHERE locality = :locality ORDER BY timestamp DESC")
    fun getBusinessListings(locality: String): Flow<List<BusinessListing>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBusinessListing(listing: BusinessListing)

    // Society discussions (Community level)
    @Query("SELECT * FROM society_discussions WHERE locality = :locality AND societyName = :societyName ORDER BY timestamp DESC")
    fun getSocietyDiscussions(locality: String, societyName: String): Flow<List<SocietyDiscussion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSocietyDiscussion(discussion: SocietyDiscussion): Long

    // Society discussion comments (Replies to Community level)
    @Query("SELECT * FROM society_comments WHERE discussionId = :discussionId ORDER BY timestamp ASC")
    fun getCommentsForDiscussion(discussionId: Int): Flow<List<SocietyComment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSocietyComment(comment: SocietyComment)

    // Query to check if the database is empty (to decide whether to prepopulate)
    @Query("SELECT COUNT(*) FROM locality_posts")
    suspend fun getPostCount(): Int
}
