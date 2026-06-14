package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class LocalityViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = LocalAppRepository(db.localAppDao())

    val activeLocality = MutableStateFlow("Bandra")
    val activeSociety = MutableStateFlow("Mount Mary Co-op")

    // Use state lists driven by reactive Flow collection
    private val _posts = MutableStateFlow<List<LocalityPost>>(emptyList())
    val posts: StateFlow<List<LocalityPost>> = _posts

    private val _businessListings = MutableStateFlow<List<BusinessListing>>(emptyList())
    val businessListings: StateFlow<List<BusinessListing>> = _businessListings

    private val _societyDiscussions = MutableStateFlow<List<SocietyDiscussion>>(emptyList())
    val societyDiscussions: StateFlow<List<SocietyDiscussion>> = _societyDiscussions

    // Active comments state for expanded posts / discussions
    private val _activePostComments = MutableStateFlow<List<PostComment>>(emptyList())
    val activePostComments: StateFlow<List<PostComment>> = _activePostComments

    private val _activeSocietyComments = MutableStateFlow<List<SocietyComment>>(emptyList())
    val activeSocietyComments: StateFlow<List<SocietyComment>> = _activeSocietyComments

    init {
        viewModelScope.launch {
            // First check and prepopulate with realistic examples
            repository.checkAndPrepopulate()
            
            // Observe joint locality & society state reactively
            combine(activeLocality, activeSociety) { loc, soc ->
                Pair(loc, soc)
            }.collect { (loc, soc) ->
                observeData(loc, soc)
            }
        }
    }

    private var observeJobPosts: kotlinx.coroutines.Job? = null
    private var observeJobBiz: kotlinx.coroutines.Job? = null
    private var observeJobSoc: kotlinx.coroutines.Job? = null

    private fun observeData(locality: String, society: String) {
        observeJobPosts?.cancel()
        observeJobPosts = viewModelScope.launch {
            repository.getPosts(locality).collect {
                _posts.value = it
            }
        }

        observeJobBiz?.cancel()
        observeJobBiz = viewModelScope.launch {
            repository.getBusinessListings(locality).collect {
                _businessListings.value = it
            }
        }

        observeJobSoc?.cancel()
        observeJobSoc = viewModelScope.launch {
            repository.getSocietyDiscussions(locality, society).collect {
                _societyDiscussions.value = it
            }
        }
    }

    // Dynamic Comments Observation matching currently expanded post or discussion
    private var commentJob: kotlinx.coroutines.Job? = null
    fun observeCommentsForPost(postId: Int) {
        commentJob?.cancel()
        commentJob = viewModelScope.launch {
            repository.getCommentsForPost(postId).collect {
                _activePostComments.value = it
            }
        }
    }

    private var societyCommentJob: kotlinx.coroutines.Job? = null
    fun observeCommentsForDiscussion(discussionId: Int) {
        societyCommentJob?.cancel()
        societyCommentJob = viewModelScope.launch {
            repository.getCommentsForDiscussion(discussionId).collect {
                _activeSocietyComments.value = it
            }
        }
    }

    fun selectLocality(locality: String) {
        activeLocality.value = locality
        // Automatically set a default society when locality is changed
        when (locality) {
            "Bandra" -> activeSociety.value = "Mount Mary Co-op"
            "Juhu" -> activeSociety.value = "Seaside Apartments"
            "Indiranagar" -> activeSociety.value = "Lotus Heights"
            "Colaba" -> activeSociety.value = "Sea Breeze Society"
            else -> activeSociety.value = "$locality Green Society"
        }
    }

    fun selectSociety(societyName: String) {
        activeSociety.value = societyName
    }

    // Post creation
    fun createPost(content: String, authorName: String) {
        viewModelScope.launch {
            repository.insertPost(
                LocalityPost(
                    locality = activeLocality.value,
                    authorName = authorName,
                    authorRole = "Local Resident",
                    content = content
                )
            )
        }
    }

    fun replyToPost(postId: Int, content: String, authorName: String) {
        viewModelScope.launch {
            repository.insertComment(
                PostComment(
                    postId = postId,
                    authorName = authorName,
                    authorRole = "Local Resident",
                    content = content
                )
            )
        }
    }

    fun createBusinessListing(name: String, category: String, desc: String, contact: String, address: String, ownerName: String) {
        viewModelScope.launch {
            repository.insertBusinessListing(
                BusinessListing(
                    locality = activeLocality.value,
                    businessName = name,
                    category = category,
                    description = desc,
                    contact = contact,
                    address = address,
                    addedBy = if (ownerName.isBlank()) "Resident listing" else "$ownerName (Owner)"
                )
            )
        }
    }

    fun createSocietyDiscussion(title: String, content: String, category: String, authorName: String) {
        viewModelScope.launch {
            repository.insertSocietyDiscussion(
                SocietyDiscussion(
                    locality = activeLocality.value,
                    societyName = activeSociety.value,
                    authorName = authorName,
                    category = category,
                    title = title,
                    content = content
                )
            )
        }
    }

    fun replyToSocietyDiscussion(discussionId: Int, content: String, authorName: String) {
        viewModelScope.launch {
            repository.insertSocietyComment(
                SocietyComment(
                    discussionId = discussionId,
                    authorName = authorName,
                    content = content
                )
            )
        }
    }
}
