import SwiftUI
import CoreData
import PhotosUI

struct AddItemView: View {
    @Environment(\.managedObjectContext) private var viewContext
    @State private var name = ""
    @State private var description = ""
    @State private var selectedLocation: Location?
    @State private var selectedImage: UIImage?
    @State private var showingImagePicker = false
    @State private var showingCamera = false
    @State private var showingLocationSheet = false
    
    @FetchRequest(
        sortDescriptors: [NSSortDescriptor(keyPath: \Location.name, ascending: true)],
        animation: .default)
    private var locations: FetchedResults<Location>
    
    var body: some View {
        NavigationView {
            Form {
                Section("基本信息") {
                    TextField("物品名称", text: $name)
                    TextField("描述（可选）", text: $description, axis: .vertical)
                        .lineLimit(3...6)
                }
                
                Section("图片") {
                    if let image = selectedImage {
                        HStack {
                            Image(uiImage: image)
                                .resizable()
                                .aspectRatio(contentMode: .fit)
                                .frame(height: 100)
                                .clipShape(RoundedRectangle(cornerRadius: 8))
                            
                            Spacer()
                            
                            Button("更换图片") {
                                showImageOptions()
                            }
                            .foregroundColor(.blue)
                        }
                    } else {
                        Button(action: showImageOptions) {
                            HStack {
                                Image(systemName: "camera")
                                    .foregroundColor(.blue)
                                Text("添加图片")
                                    .foregroundColor(.blue)
                                Spacer()
                                Image(systemName: "chevron.right")
                                    .foregroundColor(.gray)
                                    .font(.caption)
                            }
                        }
                    }
                }
                
                Section("位置") {
                    Button(action: { showingLocationSheet = true }) {
                        HStack {
                            Image(systemName: "location")
                                .foregroundColor(.blue)
                            if let location = selectedLocation {
                                Text(location.name ?? "未知位置")
                                    .foregroundColor(.primary)
                            } else {
                                Text("选择位置")
                                    .foregroundColor(.blue)
                            }
                            Spacer()
                            Image(systemName: "chevron.right")
                                .foregroundColor(.gray)
                                .font(.caption)
                        }
                    }
                }
            }
            .navigationTitle("添加物品")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button("取消") {
                        clearForm()
                    }
                }
                
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("保存") {
                        saveItem()
                    }
                    .disabled(name.isEmpty)
                }
            }
        }
        .sheet(isPresented: $showingImagePicker) {
            ImagePicker(selectedImage: $selectedImage, sourceType: .photoLibrary)
        }
        .sheet(isPresented: $showingCamera) {
            ImagePicker(selectedImage: $selectedImage, sourceType: .camera)
        }
        .sheet(isPresented: $showingLocationSheet) {
            LocationSelectionView(selectedLocation: $selectedLocation, locations: Array(locations))
        }
    }
    
    private func showImageOptions() {
        let alert = UIAlertController(title: "选择图片", message: nil, preferredStyle: .actionSheet)
        
        alert.addAction(UIAlertAction(title: "拍照", style: .default) { _ in
            showingCamera = true
        })
        
        alert.addAction(UIAlertAction(title: "从相册选择", style: .default) { _ in
            showingImagePicker = true
        })
        
        if selectedImage != nil {
            alert.addAction(UIAlertAction(title: "删除图片", style: .destructive) { _ in
                selectedImage = nil
            })
        }
        
        alert.addAction(UIAlertAction(title: "取消", style: .cancel))
        
        if let windowScene = UIApplication.shared.connectedScenes.first as? UIWindowScene,
           let rootViewController = windowScene.windows.first?.rootViewController {
            rootViewController.present(alert, animated: true)
        }
    }
    
    private func saveItem() {
        let newItem = Item(context: viewContext)
        newItem.id = UUID()
        newItem.name = name
        newItem.itemDescription = description.isEmpty ? nil : description
        newItem.location = selectedLocation
        newItem.createdAt = Date()
        newItem.updatedAt = Date()
        newItem.isFavorite = false
        newItem.isArchived = false
        
        // 保存图片
        if let image = selectedImage {
            saveImage(image, for: newItem)
        }
        
        do {
            try viewContext.save()
            clearForm()
        } catch {
            let nsError = error as NSError
            fatalError("Unresolved error \(nsError), \(nsError.userInfo)")
        }
    }
    
    private func saveImage(_ image: UIImage, for item: Item) {
        guard let data = image.jpegData(compressionQuality: 0.8) else { return }
        
        let documentsPath = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0]
        let imagePath = documentsPath.appendingPathComponent("\(UUID().uuidString).jpg")
        
        do {
            try data.write(to: imagePath)
            item.imagePath = imagePath.path
        } catch {
            print("保存图片失败: \(error)")
        }
    }
    
    private func clearForm() {
        name = ""
        description = ""
        selectedLocation = nil
        selectedImage = nil
    }
}

struct LocationSelectionView: View {
    @Binding var selectedLocation: Location?
    let locations: [Location]
    @Environment(\.dismiss) private var dismiss
    @Environment(\.managedObjectContext) private var viewContext
    @State private var showingAddLocation = false
    @State private var newLocationName = ""
    @State private var newLocationDescription = ""
    
    var body: some View {
        NavigationView {
            List {
                Section {
                    Button("无位置") {
                        selectedLocation = nil
                        dismiss()
                    }
                    .foregroundColor(selectedLocation == nil ? .blue : .primary)
                }
                
                if !locations.isEmpty {
                    Section("现有位置") {
                        ForEach(locations, id: \.id) { location in
                            Button(action: {
                                selectedLocation = location
                                dismiss()
                            }) {
                                HStack {
                                    VStack(alignment: .leading) {
                                        Text(location.name ?? "未知位置")
                                            .foregroundColor(.primary)
                                        if let description = location.itemDescription, !description.isEmpty {
                                            Text(description)
                                                .font(.caption)
                                                .foregroundColor(.secondary)
                                        }
                                    }
                                    Spacer()
                                    if selectedLocation?.id == location.id {
                                        Image(systemName: "checkmark")
                                            .foregroundColor(.blue)
                                    }
                                }
                            }
                        }
                    }
                }
                
                Section {
                    Button("添加新位置") {
                        showingAddLocation = true
                    }
                    .foregroundColor(.blue)
                }
            }
            .navigationTitle("选择位置")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("完成") {
                        dismiss()
                    }
                }
            }
        }
        .alert("添加新位置", isPresented: $showingAddLocation) {
            TextField("位置名称", text: $newLocationName)
            TextField("描述（可选）", text: $newLocationDescription)
            Button("添加") {
                addNewLocation()
            }
            .disabled(newLocationName.isEmpty)
            Button("取消", role: .cancel) {
                newLocationName = ""
                newLocationDescription = ""
            }
        }
    }
    
    private func addNewLocation() {
        let newLocation = Location(context: viewContext)
        newLocation.id = UUID()
        newLocation.name = newLocationName
        newLocation.itemDescription = newLocationDescription.isEmpty ? nil : newLocationDescription
        
        do {
            try viewContext.save()
            selectedLocation = newLocation
            newLocationName = ""
            newLocationDescription = ""
        } catch {
            print("添加位置失败: \(error)")
        }
    }
}

#Preview {
    AddItemView().environment(\.managedObjectContext, PersistenceController.preview.container.viewContext)
}