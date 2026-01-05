import SwiftUI
import CoreData

struct HomeView: View {
    @Environment(\.managedObjectContext) private var viewContext
    @FetchRequest(
        sortDescriptors: [NSSortDescriptor(keyPath: \Item.updatedAt, ascending: false)],
        animation: .default)
    private var items: FetchedResults<Item>
    
    @State private var searchText = ""
    @State private var showingFavoritesOnly = false
    
    var filteredItems: [Item] {
        var filtered = Array(items)
        
        if showingFavoritesOnly {
            filtered = filtered.filter { $0.isFavorite }
        }
        
        if !searchText.isEmpty {
            filtered = filtered.filter { item in
                item.name?.localizedCaseInsensitiveContains(searchText) == true ||
                item.itemDescription?.localizedCaseInsensitiveContains(searchText) == true
            }
        }
        
        return filtered.filter { !$0.isArchived }
    }

    var body: some View {
        NavigationView {
            VStack {
                // 搜索栏和过滤器
                HStack {
                    HStack {
                        Image(systemName: "magnifyingglass")
                            .foregroundColor(.gray)
                        TextField("搜索物品...", text: $searchText)
                    }
                    .padding(.horizontal, 12)
                    .padding(.vertical, 8)
                    .background(Color(.systemGray6))
                    .cornerRadius(10)
                    
                    Button(action: {
                        showingFavoritesOnly.toggle()
                    }) {
                        Image(systemName: showingFavoritesOnly ? "heart.fill" : "heart")
                            .foregroundColor(showingFavoritesOnly ? .red : .gray)
                    }
                }
                .padding(.horizontal)
                
                // 物品列表
                if filteredItems.isEmpty {
                    VStack(spacing: 20) {
                        Image(systemName: "archivebox")
                            .font(.system(size: 60))
                            .foregroundColor(.gray)
                        Text(searchText.isEmpty ? "暂无物品" : "未找到匹配的物品")
                            .font(.title2)
                            .foregroundColor(.gray)
                        Text("点击下方添加按钮开始记录您的物品")
                            .font(.body)
                            .foregroundColor(.secondary)
                            .multilineTextAlignment(.center)
                    }
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                } else {
                    List {
                        ForEach(filteredItems, id: \.id) { item in
                            NavigationLink(destination: ItemDetailView(item: item)) {
                                ItemRowView(item: item)
                            }
                        }
                        .onDelete(perform: deleteItems)
                    }
                    .listStyle(PlainListStyle())
                }
            }
            .navigationTitle("我的物品")
            .navigationBarTitleDisplayMode(.large)
        }
    }
    
    private func deleteItems(offsets: IndexSet) {
        withAnimation {
            offsets.map { filteredItems[$0] }.forEach(viewContext.delete)
            
            do {
                try viewContext.save()
            } catch {
                let nsError = error as NSError
                fatalError("Unresolved error \(nsError), \(nsError.userInfo)")
            }
        }
    }
}

struct ItemRowView: View {
    let item: Item
    @Environment(\.managedObjectContext) private var viewContext
    
    var body: some View {
        HStack(spacing: 12) {
            // 物品图片
            AsyncImage(url: item.imagePath != nil ? URL(fileURLWithPath: item.imagePath!) : nil) { image in
                image
                    .resizable()
                    .aspectRatio(contentMode: .fill)
            } placeholder: {
                RoundedRectangle(cornerRadius: 8)
                    .fill(Color(.systemGray5))
                    .overlay(
                        Image(systemName: "photo")
                            .foregroundColor(.gray)
                    )
            }
            .frame(width: 60, height: 60)
            .clipShape(RoundedRectangle(cornerRadius: 8))
            
            // 物品信息
            VStack(alignment: .leading, spacing: 4) {
                Text(item.name ?? "未命名物品")
                    .font(.headline)
                    .lineLimit(1)
                
                if let description = item.itemDescription, !description.isEmpty {
                    Text(description)
                        .font(.caption)
                        .foregroundColor(.secondary)
                        .lineLimit(2)
                }
                
                HStack {
                    if let location = item.location?.name {
                        Label(location, systemImage: "location")
                            .font(.caption)
                            .foregroundColor(.secondary)
                    }
                    
                    Spacer()
                    
                    if item.isFavorite {
                        Image(systemName: "heart.fill")
                            .foregroundColor(.red)
                            .font(.caption)
                    }
                }
            }
            
            Spacer()
        }
        .padding(.vertical, 4)
    }
}

#Preview {
    HomeView().environment(\.managedObjectContext, PersistenceController.preview.container.viewContext)
}