package com.found.app.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.found.app.R
import com.found.app.utils.CameraUtils
import com.found.app.viewmodel.AddItemViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun AddItemScreen(
    onNavigateBack: () -> Unit,
    onItemSaved: () -> Unit = {},
    viewModel: AddItemViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val locations by viewModel.locations.collectAsState()
    val tags by viewModel.tags.collectAsState()
    
    var showLocationDialog by remember { mutableStateOf(false) }
    var showTagDialog by remember { mutableStateOf(false) }
    var showMessage by remember { mutableStateOf<String?>(null) }
    
    // 相机权限
    val cameraPermissionState = rememberPermissionState(
        android.Manifest.permission.CAMERA
    )
    
    // 相机启动器
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && imageUri != null) {
            viewModel.updateImagePath(imageUri.toString())
        }
    }

    // 消息显示
    showMessage?.let { message ->
        LaunchedEffect(message) {
            kotlinx.coroutines.delay(3000)
            showMessage = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.add_item_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        },
        snackbarHost = {
            showMessage?.let { message ->
                Snackbar(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(message)
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 拍照区域
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clickable {
                        if (cameraPermissionState.status.isGranted) {
                            imageUri = CameraUtils.createImageUri(context)
                            imageUri?.let { cameraLauncher.launch(it) }
                        } else {
                            cameraPermissionState.launchPermissionRequest()
                        }
                    },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.imagePath.isNotEmpty()) {
                        AsyncImage(
                            model = uiState.imagePath,
                            contentDescription = "物品图片",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "拍照",
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("点击拍照")
                        }
                    }
                }
            }

            // 物品名称
            OutlinedTextField(
                value = uiState.name,
                onValueChange = viewModel::updateName,
                label = { Text(stringResource(R.string.item_name)) },
                modifier = Modifier.fillMaxWidth()
            )

            // 物品描述
            OutlinedTextField(
                value = uiState.description,
                onValueChange = viewModel::updateDescription,
                label = { Text(stringResource(R.string.item_description)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            // 位置选择
            OutlinedTextField(
                value = uiState.selectedLocation?.name ?: "",
                onValueChange = { },
                label = { Text(stringResource(R.string.location)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showLocationDialog = true },
                enabled = false,
                trailingIcon = {
                    TextButton(onClick = { showLocationDialog = true }) {
                        Text("选择")
                    }
                }
            )

            // 标签选择
            Text(
                text = stringResource(R.string.tags),
                style = MaterialTheme.typography.titleMedium
            )
            
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tags) { tag ->
                    FilterChip(
                        onClick = { viewModel.toggleTag(tag) },
                        label = { Text(tag.name) },
                        selected = uiState.selectedTags.contains(tag)
                    )
                }
                item {
                    OutlinedButton(
                        onClick = { showTagDialog = true }
                    ) {
                        Text("添加标签")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 保存按钮
            Button(
                onClick = {
                    viewModel.saveItem(
                        onSuccess = {
                            showMessage = "物品保存成功"
                            onItemSaved()
                        },
                        onError = { error ->
                            showMessage = error
                        }
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(stringResource(R.string.save))
                }
            }
        }
    }

    // 位置选择对话框
    if (showLocationDialog) {
        LocationSelectionDialog(
            locations = locations,
            onLocationSelected = { location ->
                viewModel.selectLocation(location)
                showLocationDialog = false
            },
            onCreateNew = { name ->
                viewModel.createDefaultLocation(name)
                showLocationDialog = false
            },
            onDismiss = { showLocationDialog = false }
        )
    }

    // 标签创建对话框
    if (showTagDialog) {
        TagCreationDialog(
            onTagCreated = { name ->
                viewModel.createDefaultTag(name)
                showTagDialog = false
            },
            onDismiss = { showTagDialog = false }
        )
    }
}

@Composable
fun LocationSelectionDialog(
    locations: List<com.found.app.data.entity.Location>,
    onLocationSelected: (com.found.app.data.entity.Location) -> Unit,
    onCreateNew: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var newLocationName by remember { mutableStateOf("") }
    var showCreateNew by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择位置") },
        text = {
            Column {
                if (showCreateNew) {
                    OutlinedTextField(
                        value = newLocationName,
                        onValueChange = { newLocationName = it },
                        label = { Text("位置名称") },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    locations.forEach { location ->
                        TextButton(
                            onClick = { onLocationSelected(location) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = location.name,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    
                    TextButton(
                        onClick = { showCreateNew = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("创建新位置")
                    }
                }
            }
        },
        confirmButton = {
            if (showCreateNew) {
                TextButton(
                    onClick = {
                        if (newLocationName.isNotBlank()) {
                            onCreateNew(newLocationName)
                        }
                    }
                ) {
                    Text("创建")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
fun TagCreationDialog(
    onTagCreated: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var tagName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("创建标签") },
        text = {
            OutlinedTextField(
                value = tagName,
                onValueChange = { tagName = it },
                label = { Text("标签名称") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (tagName.isNotBlank()) {
                        onTagCreated(tagName)
                    }
                }
            ) {
                Text("创建")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}