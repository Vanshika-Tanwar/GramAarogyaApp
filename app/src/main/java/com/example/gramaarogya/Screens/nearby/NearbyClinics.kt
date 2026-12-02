package com.example.gramaarogya.Screens.nearby

import android.annotation.SuppressLint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.gramaarogya.Database.AppDatabase
import com.example.gramaarogya.Models.Clinics
import com.example.gramaarogya.R
import com.example.gramaarogya.Screens.maps.MapScreen
import com.example.gramaarogya.Screens.maps.MapsViewModel
import com.example.gramaarogya.ui.theme.bgWhite
import com.example.gramaarogya.ui.theme.borderLightGrey
import com.example.gramaarogya.ui.theme.searchBarGrey
import com.example.gramaarogya.ui.theme.textLightGrey

@SuppressLint("ViewModelConstructorInComposable")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyClinics(navHostController: NavHostController) {
    val context = LocalContext.current
    val mapsViewModel: MapsViewModel = viewModel()
    val savedClinicViewModel: SavedClinicViewModel = viewModel(
        factory = SavedClinicViewModelFactory(
            AppDatabase.getDatabase(context).savedClinicDao()
        )
    )

    val clinicList = mapsViewModel.state.nearbyClinics
    val savedClinics by savedClinicViewModel.savedClinics.collectAsState()

    var text by remember { mutableStateOf("") }
    var active by remember { mutableStateOf(false) }

    val filteredClinicList = remember(clinicList, text) {
        if (text.isBlank()) {
            clinicList
        } else {
            clinicList.filter {
                it.title.contains(text, ignoreCase = true) || it.address.contains(text, ignoreCase = true)
            }
        }
    }

    Scaffold(
        containerColor = bgWhite,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .background(bgWhite)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .background(bgWhite)
                    .fillMaxSize()
                    .align(Alignment.Center)
            ) {
                CustomSearchBar(
                    text = text,
                    onTextChange = {
                        text = it
                        active = it.isNotEmpty()
                    },
                    onSearch = {
                        active = false
                    },
                    onCloseClick = {
                        text = ""
                        active = false
                    },
                    active = active,
                    modifier = Modifier.padding(top = 16.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier.padding(horizontal = 10.dp)
                ) {
                    if (text.isEmpty() && !active) {
                        Text(text = stringResource(R.string.clinics_start_typing))
                    } else {
                        Text(text = stringResource(R.string.clinics_results_for, text))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .background(Color.White)
                        .fillMaxWidth()
                        .fillMaxHeight(0.45f)
                ) {
                    MapScreen(mapsViewModel)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(25.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, bgWhite),
                                    startY = 0f,
                                    endY = Float.POSITIVE_INFINITY
                                )
                            )
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .height(25.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(bgWhite, Color.Transparent),
                                    startY = 0f,
                                    endY = Float.POSITIVE_INFINITY
                                )
                            )
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp)
                        .shadow(
                            elevation = 8.dp,
                            spotColor = Color.Black.copy(alpha = 0.3f),
                            ambientColor = Color.Black.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .background(Color.White, RoundedCornerShape(10.dp))
                        .border(
                            border = BorderStroke(width = 1.dp, color = borderLightGrey),
                            shape = RoundedCornerShape(10.dp)
                        )
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 6.dp)
                    ) {
                        items(filteredClinicList) { clinics ->
                            val isSaved = savedClinics.any {
                                it.title == clinics.title && it.address == clinics.address
                            }
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(12.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = searchBarGrey
                                )
                            ) {
                                displayClinics(
                                    clinics = clinics,
                                    isSaved = isSaved,
                                    onFavoriteClick = {
                                        savedClinicViewModel.toggleSaveClinic(clinics)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun displayClinics(
    clinics: Clinics,
    isSaved: Boolean = false,
    onFavoriteClick: () -> Unit = {}
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 5.dp, vertical = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(5.dp)
        ) {
            Text(text = clinics.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = stringResource(R.string.clinics_cd_location)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = clinics.address,
                    style = TextStyle(color = textLightGrey)
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = stringResource(R.string.clinics_cd_call)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Default.Videocam,
                    contentDescription = stringResource(R.string.clinics_cd_video_call)
                )
                Spacer(modifier = Modifier.width(2.dp))
                if (clinics.phoneNo != 0L) {
                    Text(
                        text = clinics.phoneNo.toString(),
                        style = TextStyle(color = textLightGrey),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
        }
        IconButton(onClick = onFavoriteClick) {
            Icon(
                imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = stringResource(R.string.profile_favorite_cd),
                tint = if (isSaved) Color.Red else Color.Gray
            )
        }
    }
}

@Composable
fun CustomSearchBar(
    text: String,
    onTextChange: (String) -> Unit,
    onSearch: () -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextField(
            value = text,
            onValueChange = onTextChange,
            modifier = modifier
                .fillMaxWidth(0.9f)
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(10.dp),
                    spotColor = Color.Black.copy(alpha = 0.6f),
                    ambientColor = Color.Black.copy(alpha = 0.5f)
                )
                .border(
                    border = BorderStroke(width = 0.5.dp, color = borderLightGrey),
                    shape = RoundedCornerShape(10.dp)
                ),
            placeholder = {
                Text(text = stringResource(R.string.clinics_search_hint), color = Color.Gray)
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = stringResource(R.string.common_search)
                )
            },
            trailingIcon = {
                if (active) {
                    Icon(
                        modifier = Modifier.clickable { onCloseClick() },
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.common_close)
                    )
                }
            },
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.White,
                cursorColor = Color.Black,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            shape = RoundedCornerShape(10.dp),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Search
            ),
            keyboardActions = KeyboardActions(
                onSearch = { onSearch() }
            )
        )
    }
}
