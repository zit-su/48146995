package com.example.data

import kotlinx.coroutines.flow.Flow

class LocalAppRepository(private val dao: LocalAppDao) {
    fun getPosts(locality: String): Flow<List<LocalityPost>> = dao.getPostsByLocality(locality)
    
    fun getCommentsForPost(postId: Int): Flow<List<PostComment>> = dao.getCommentsForPost(postId)
    
    fun getBusinessListings(locality: String): Flow<List<BusinessListing>> = dao.getBusinessListings(locality)
    
    fun getSocietyDiscussions(locality: String, societyName: String): Flow<List<SocietyDiscussion>> = 
        dao.getSocietyDiscussions(locality, societyName)
        
    fun getCommentsForDiscussion(discussionId: Int): Flow<List<SocietyComment>> = 
        dao.getCommentsForDiscussion(discussionId)

    suspend fun insertPost(post: LocalityPost): Long = dao.insertPost(post)
    
    suspend fun insertComment(comment: PostComment) = dao.insertComment(comment)
    
    suspend fun insertBusinessListing(listing: BusinessListing) = dao.insertBusinessListing(listing)
    
    suspend fun insertSocietyDiscussion(discussion: SocietyDiscussion): Long = dao.insertSocietyDiscussion(discussion)
    
    suspend fun insertSocietyComment(comment: SocietyComment) = dao.insertSocietyComment(comment)

    suspend fun checkAndPrepopulate() {
        if (dao.getPostCount() == 0) {
            // Prepopulate Bandra
            val post1Id = dao.insertPost(
                LocalityPost(
                    locality = "Bandra",
                    authorName = "Ananya Sen",
                    authorRole = "Carter Road Resident",
                    content = "Hey everyone! Anyone up for playing pickleball this evening? Looking for a partner to play from 6:00 PM to 7:00 PM. I have extra rackets if you need them!"
                )
            ).toInt()

            dao.insertComment(
                PostComment(
                    postId = post1Id,
                    authorName = "Kabir Mehta",
                    authorRole = "Bandra West Resident",
                    content = "Hey Ananya! I would love to play. I've been looking for a partner too. Is Carter Road court fine with you?"
                )
            )

            dao.insertComment(
                PostComment(
                    postId = post1Id,
                    authorName = "Ananya Sen",
                    authorRole = "Carter Road Resident",
                    content = "Yes, absolutely! Let's meet at Carter Road court at 5:50 PM. Awesome!"
                )
            )

            dao.insertPost(
                LocalityPost(
                    locality = "Bandra",
                    authorName = "Vikram Deshmukh",
                    authorRole = "Pali Hill Resident",
                    content = "Is anyone else experiencing water pressure issues in Pali Hill area this morning? Municipal pipe repairs were going on yesterday near Pali Naka."
                )
            )

            // Prepopulate Business Listings (Bandra)
            dao.insertBusinessListing(
                BusinessListing(
                    locality = "Bandra",
                    businessName = "The Green Leaf Cafe",
                    category = "Cafe",
                    description = "Fresh organic sourdough breads, artisanal filter coffee, and custom keto plates! Beautiful green courtyard to work from. Bandra locals get a flat 15% off this entire week!",
                    contact = "+91 98334 11223",
                    address = "Plot 15, Near Carter Road Promenade, Bandra West",
                    addedBy = "Rohan Nair (Owner)"
                )
            )

            dao.insertBusinessListing(
                BusinessListing(
                    locality = "Bandra",
                    businessName = "Zen Aesthetics Salon & Spa",
                    category = "Salon",
                    description = "Pamper yourself with modern styling, luxury hair spas, and organic skin therapies inside Pali Hill! Special inaugural offer: Complimentary head massage with any haircut for local residents.",
                    contact = "+91 96191 44556",
                    address = "Shop 4, Pali Hill Heights, Bandra West",
                    addedBy = "Simran Kaur (Owner)"
                )
            )

            dao.insertBusinessListing(
                BusinessListing(
                    locality = "Bandra",
                    businessName = "Apex Plumber & Electricals",
                    category = "Plumbing/Repair",
                    description = "Emergency repair services for societies in Bandra West. Leakage fixing, geyser installations, and short-circuit troubleshooting. Prompt service within 30 minutes.",
                    contact = "+91 91223 34455",
                    address = "Hill Road Market, Bandra West",
                    addedBy = "Sanjay Patil"
                )
            )

            // Prepopulate Society Discussions for Mount Mary Co-op (Bandra)
            val disc1Id = dao.insertSocietyDiscussion(
                SocietyDiscussion(
                    locality = "Bandra",
                    societyName = "Mount Mary Co-op",
                    authorName = "Arun Malhotra",
                    category = "Parking",
                    title = "Commercial tempo parking block outside main gate",
                    content = "It has been three days that delivery and commercial tempos are parking directly on our main gate ramp, blocking resident cars from entering. We should file a joint request with the municipal office or put up a restrictive board."
                )
            ).toInt()

            dao.insertSocietyComment(
                SocietyComment(
                    discussionId = disc1Id,
                    authorName = "Tina D'Souza",
                    content = "Absolutely. Yesterday I had to wait 15 minutes just to get my car in. Let's speak to security to not allow them to park on the ramp at all."
                )
            )

            dao.insertSocietyComment(
                SocietyComment(
                    discussionId = disc1Id,
                    authorName = "Arun Malhotra",
                    content = "Agree, Tina. I will ask the security supervisor this evening to enforce this strictly."
                )
            )

            val disc2Id = dao.insertSocietyDiscussion(
                SocietyDiscussion(
                    locality = "Bandra",
                    societyName = "Mount Mary Co-op",
                    authorName = "Ritu Sen",
                    category = "Maid/Cook",
                    title = "Looking for a reliable full-time maid or cook",
                    content = "Hi neighbors! Our long-time cook is relocating to her village. Does anyone have recommendations for a reliable cook who can make healthy home-style food? Needed from next week."
                )
            ).toInt()

            dao.insertSocietyComment(
                SocietyComment(
                    discussionId = disc2Id,
                    authorName = "Meera Joshi",
                    content = "Our cook Sunita has a free slot in the morning from 8:00 to 9:30 AM. She is wonderful and makes amazing food! I can share her contact details."
                )
            )

            dao.insertSocietyComment(
                SocietyComment(
                    discussionId = disc2Id,
                    authorName = "Ritu Sen",
                    content = "Oh, that would be incredibly helpful, Meera! Please share her number, I will speak to her today."
                )
            )

            // Prepopulate another locality too: Juhu / Seaside Apartments
            val postJuhuId = dao.insertPost(
                LocalityPost(
                    locality = "Juhu",
                    authorName = "Rahul Verma",
                    authorRole = "Juhu Beach Resident",
                    content = "Looking for cycling partners for early morning rides around Juhu and Versova. Usually starting at 6:00 AM. Let me know if anyone wants to join!"
                )
            ).toInt()

            dao.insertComment(
                PostComment(
                    postId = postJuhuId,
                    authorName = "Nisha Roy",
                    authorRole = "Versova Resident",
                    content = "Hey Rahul, I cycle every alternate day! Count me in for tomorrow's run."
                )
            )

            dao.insertBusinessListing(
                BusinessListing(
                    locality = "Juhu",
                    businessName = "Juhu Beach Brews",
                    category = "Cafe",
                    description = "Ocean-facing open-air cafe serving vegan options and artisanal cold brews! Perfect spot after morning jogging.",
                    contact = "+91 99999 88888",
                    address = "Opposite Juhu Beach Promenade",
                    addedBy = "Aniket Shah"
                )
            )

            val discJuhuId = dao.insertSocietyDiscussion(
                SocietyDiscussion(
                    locality = "Juhu",
                    societyName = "Seaside Apartments",
                    authorName = "Pradeep Kumar",
                    category = "Security",
                    title = "CCTV camera installation in back alleyway",
                    content = "We need additional cameras for the backside staircase security. Some suspicious activities were reported by the watchman last Sunday."
                )
            ).toInt()

            dao.insertSocietyComment(
                SocietyComment(
                    discussionId = discJuhuId,
                    authorName = "Asha Mehta",
                    content = "Yes, security should be our top priority. We need this approved in the next General Body Meeting."
                )
            )
        }
    }
}
