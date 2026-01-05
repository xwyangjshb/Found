import SwiftUI
import CoreData
import PhotosUI

struct ItemDetailView: View {
    let item: Item
    @Environment(\.managedObjectContext) private var viewContext
    @Environment(\.dismiss) private var dismiss
    @State private var showingImagePicker = false
    @State private var showingCamera = false
    @State private var selectedImage: UIImage?
    @State private var showingEditSheet = false
    
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                // 物品图片
                imageSection
                
                // 物品基本信息
                VStack(alignment: .leading, spacing: 12) {
                    Text(item.name ?? "未命名物品")
                        .font(.largeTitle)
                        .fontWeight(.bold)
                    
                    if let description = item.itemDescription, !description.isEmpty {
                        Text(description)
                            .font(.body)
                            .foregroundColor(.secondary)
                    }
                    
                    // 位置信息
                    if let location = item.location {
                        HStack {
                            Image(systemName: "location")
                                .foregroundColor(.blue)
                            Text(location.name ?? "未知位置")
                                .font(.subheadline)
                        }
                    }
                    
                    // 标签
                    if let tags = item.tags?.allObjects as? [Tag], !tags.isEmpty {
                        ScrollView(.horizontal, showsIndicators: false) {
                            HStack {
                                ForEach(tags, id: \.id) { tag in
                                    TagView(tag: tag)
                                }
                            }
                            .padding(.horizontal)
                        }
                    }
                    
                    // 时间信息
                    VStack(alignment: .leading, spacing: 4) {
                        if let createdAt = item.createdAt {
                            HStack {
                                Image(systemName: "calendar")
                                    .foregroundColor(.gray)
                                Text("创建时间: \(createdAt, formatter: dateFormatter)")
                                    .font(.caption)
                                    .foregroundColor(.secondary)
                            }
                        }
                        
                        if let updatedAt = item.updatedAt {
                            HStack {
                                Image(systemName: "clock")
                                    .foregroundColor(.gray)
                                Text("更新时间: \(updatedAt, formatter: dateFormatter)")
                                    .font(.caption)
                                    .foregroundColor(.secondary)
                            }
                        }
                    }
                }
                .padding(.horizontal)
            }
        }
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .navigationBarTrailing) {
                Menu {
                    Button(action: { showingEditSheet = true }) {
                        Label("编辑", systemImage: "pencil")
                    }
                    
                    Button(action: toggleFavorite) {
                        Label(item.isFavorite ? "取消收藏" : "收藏", 
                              systemImage: item.isFavorite ? "heart.slash" : "heart")
                    }
                    
                    Button(action: toggleArchive) {
                        Label(item.isArchived ? "取消归档" : "归档", 
                              systemImage: item.isArchived ? "archivebox" : "archivebox.fill")
                    }
                    
                    Divider()
                    
                    Button(role: .destructive, action: deleteItem) {
                        Label("删除", systemImage: "trash")
                    }
                } label: {
                    Image(systemName: "ellipsis.circle")
                }
            }
        }
        .sheet(isPresented: $showingEditSheet) {
            EditItemView(item: item)
        }
        .sheet(isPresented: $showingImagePicker) {
            ImagePicker(selectedImage: $selectedImage, sourceType: .photoLibrary)
        }
        .sheet(isPresented: $showingCamera) {
            ImagePicker(selectedImage: $selectedImage, sourceType: .camera)
        }
        .onChange(of: selectedImage) { newImage in
            if let image = newImage {
                saveImage(image)
            }
        }
    }
    
    private var imageSection: some View {
        VStack {
            if let imagePath = item.imagePath,
               let image = UIImage(contentsOfFile: imagePath) {
                Image(uiImage: image)
                    .resizable()
                    .aspectRatio(contentMode: .fit)
                    .frame(maxHeight: 300)
                    .clipShape(RoundedRectangle(cornerRadius: 12))
                    .onTapGesture {
                        showImageOptions()
                    }
            } else {
                RoundedRectangle(cornerRadius: 12)
                    .fill(Color(.systemGray6))
                    .frame(height: 200)
                    .overlay(
                        VStack(spacing: 12) {
                            Image(systemName: "camera")
                                .font(.system(size: 40))
                                .foregroundColor(.gray)
                            Text("点击拍照")
                                .font(.headline)
                                .foregroundColor(.gray)
                        }
                    )
                    .onTapGesture {
                        showImageOptions()
                    }
            }
        }
        .padding(.horizontal)
    }
    
    private func showImageOptions() {
        let alert = UIAlertController(title: "选择图片", message: nil, preferredStyle: .actionSheet)
        
        alert.addAction(UIAlertAction(title: "拍照", style: .default) { _ in
            showingCamera = true
        })
        
        alert.addAction(UIAlertAction(title: "从相册选择", style: .default) { _ in
            showingImagePicker = true
        })
        
        if item.imagePath != nil {
            alert.addAction(UIAlertAction(title: "删除图片", style: .destructive) { _ in
                removeImage()
            })
        }
        
        alert.addAction(UIAlertAction(title: "取消", style: .cancel))
        
        if let windowScene = UIApplication.shared.connectedScenes.first as? UIWindowScene,
           let rootViewController = windowScene.windows.first?.rootViewController {
            rootViewController.present(alert, animated: true)
        }
    }
    
    private func saveImage(_ image: UIImage) {
        guard let data = image.jpegData(compressionQuality: 0.8) else { return }
        
        let documentsPath = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0]
        let imagePath = documentsPath.appendingPathComponent("\(UUID().uuidString).jpg")
        
        do {
            try data.write(to: imagePath)
            item.imagePath = imagePath.path
            item.updatedAt = Date()
            try viewContext.save()
        } catch {
            print("保存图片失败: \(error)")
        }
    }
    
    private func removeImage() {
        if let imagePath = item.imagePath {
            try? FileManager.default.removeItem(atPath: imagePath)
        }
        item.imagePath = nil
        item.updatedAt = Date()
        try? viewContext.save()
    }
    
    private func toggleFavorite() {
        item.isFavorite.toggle()
        item.updatedAt = Date()
        try? viewContext.save()
    }
    
    private func toggleArchive() {
        item.isArchived.toggle()
        item.updatedAt = Date()
        try? viewContext.save()
    }
    
    private func deleteItem() {
        if let imagePath = item.imagePath {
            try? FileManager.default.removeItem(atPath: imagePath)
        }
        viewContext.delete(item)
        try? viewContext.save()
        dismiss()
    }
}

struct TagView: View {
    let tag: Tag
    
    var body: some View {
        HStack(spacing: 4) {
            if let icon = tag.icon {
                Text(icon)
                    .font(.caption)
            }
            Text(tag.name ?? "")
                .font(.caption)
                .fontWeight(.medium)
        }
        .padding(.horizontal, 8)
        .padding(.vertical, 4)
        .background(Color(tag.color ?? "#007AFF"))
        .foregroundColor(.white)
        .clipShape(Capsule())
    }
}

struct EditItemView: View {
    let item: Item
    @Environment(\.managedObjectContext) private var viewContext
    @Environment(\.dismiss) private var dismiss
    
    @State private var name: String
    @State private var description: String
    
    init(item: Item) {
        self.item = item
        self._name = State(initialValue: item.name ?? "")
        self._description = State(initialValue: item.itemDescription ?? "")
    }
    
    var body: some View {
        NavigationView {
            Form {
                Section("基本信息") {
                    TextField("物品名称", text: $name)
                    TextField("描述", text: $description, axis: .vertical)
                        .lineLimit(3...6)
                }
            }
            .navigationTitle("编辑物品")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button("取消") {
                        dismiss()
                    }
                }
                
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("保存") {
                        saveChanges()
                    }
                    .disabled(name.isEmpty)
                }
            }
        }
    }
    
    private func saveChanges() {
        item.name = name
        item.itemDescription = description
        item.updatedAt = Date()
        
        try? viewContext.save()
        dismiss()
    }
}

private let dateFormatter: DateFormatter = {
    let formatter = DateFormatter()
    formatter.dateStyle = .medium
    formatter.timeStyle = .short
    return formatter
}()

#Preview {
    let context = PersistenceController.preview.container.viewContext
    let sampleItem = Item(context: context)
    sampleItem.name = "示例物品"
    sampleItem.itemDescription = "这是一个示例物品的描述"
    
    return ItemDetailView(item: sampleItem)
        .environment(\.managedObjectContext, context)
}