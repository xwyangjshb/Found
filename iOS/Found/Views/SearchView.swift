import SwiftUI
import CoreData

struct SearchView: View {
    @Environment(\.managedObjectContext) private var viewContext
    @State private var searchText = ""
    @State private var selectedCategory = "全部"
    
    @FetchRequest(
        sortDescriptors: [NSSortDescriptor(keyPath: \Item.updatedAt, ascending: false)],
        animation: .default)
    private var items: FetchedResults<Item>
    
    @FetchRequest(
        sortDescriptors: [NSSortDescriptor(keyPath: \Location.name, ascending: true)],
        animation: .default)
    private var locations: FetchedResults<Location>
    
    private let categories = ["全部", "收藏", "已归档"]
    
    var filteredItems: [Item] {
        var filtered = Array(items)
        
        // 按类别过滤
        switch selectedCategory {
        case "收藏":
            filtered = filtered.filter { $0.isFavorite }
        case "已归档":
            filtered = filtered.filter { $0.isArchived }
        default:
            filtered = filtered.filter { !$0.isArchived }
        }
        
        // 按搜索文本过滤
        if !searchText.isEmpty {
            filtered = filtered.filter { item in
                item.name?.localizedCaseInsensitiveContains(searchText) == true ||
                item.itemDescription?.localizedCaseInsensitiveContains(searchText) == true ||
                item.location?.name?.localizedCaseInsensitiveContains(searchText) == true
            }
        }
        
        return filtered
    }
    
    var body: some View {
        NavigationView {
            VStack(spacing: 0) {
                // 搜索栏
                HStack {
                    HStack {
                        Image(systemName: "magnifyingglass")
                            .foregroundColor(.gray)
                        TextField("搜索物品、描述或位置...", text: $searchText)
                    }
                    .padding(.horizontal, 12)
                    .padding(.vertical, 8)
                    .background(Color(.systemGray6))
                    .cornerRadius(10)
                }
                .padding(.horizontal)
                .padding(.top)
                
                // 分类选择器
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 12) {
                        ForEach(categories, id: \.self) { category in
                            Button(action: {
                                selectedCategory = category
                            }) {
                                Text(category)
                                    .font(.subheadline)
                                    .fontWeight(.medium)
                                    .padding(.horizontal, 16)
                                    .padding(.vertical, 8)
                                    .background(selectedCategory == category ? Color.blue : Color(.systemGray6))
                                    .foregroundColor(selectedCategory == category ? .white : .primary)
                                    .clipShape(Capsule())
                            }
                        }
                    }
                    .padding(.horizontal)
                }
                .padding(.vertical)
                
                // 搜索结果
                if filteredItems.isEmpty {
                    VStack(spacing: 20) {
                        Image(systemName: searchText.isEmpty ? "magnifyingglass" : "magnifyingglass.circle")
                            .font(.system(size: 60))
                            .foregroundColor(.gray)
                        Text(searchText.isEmpty ? "输入关键词开始搜索" : "未找到匹配的物品")
                            .font(.title2)
                            .foregroundColor(.gray)
                        if !searchText.isEmpty {
                            Text("尝试使用不同的关键词或检查拼写")
                                .font(.body)
                                .foregroundColor(.secondary)
                                .multilineTextAlignment(.center)
                        }
                    }
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                } else {
                    List {
                        Section {
                            ForEach(filteredItems, id: \.id) { item in
                                NavigationLink(destination: ItemDetailView(item: item)) {
                                    SearchResultRowView(item: item, searchText: searchText)
                                }
                            }
                        } header: {
                            HStack {
                                Text("搜索结果")
                                Spacer()
                                Text("\(filteredItems.count) 个物品")
                                    .foregroundColor(.secondary)
                            }
                        }
                    }
                    .listStyle(PlainListStyle())
                }
                
                Spacer()
            }
            .navigationTitle("搜索")
            .navigationBarTitleDisplayMode(.large)
        }
    }
}

struct SearchResultRowView: View {
    let item: Item
    let searchText: String
    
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
            .frame(width: 50, height: 50)
            .clipShape(RoundedRectangle(cornerRadius: 8))
            
            // 物品信息
            VStack(alignment: .leading, spacing: 4) {
                Text(highlightedText(item.name ?? "未命名物品", searchText: searchText))
                    .font(.headline)
                    .lineLimit(1)
                
                if let description = item.itemDescription, !description.isEmpty {
                    Text(highlightedText(description, searchText: searchText))
                        .font(.caption)
                        .foregroundColor(.secondary)
                        .lineLimit(2)
                }
                
                HStack {
                    if let location = item.location?.name {
                        Label(highlightedText(location, searchText: searchText), systemImage: "location")
                            .font(.caption)
                            .foregroundColor(.secondary)
                    }
                    
                    Spacer()
                    
                    HStack(spacing: 4) {
                        if item.isFavorite {
                            Image(systemName: "heart.fill")
                                .foregroundColor(.red)
                                .font(.caption)
                        }
                        
                        if item.isArchived {
                            Image(systemName: "archivebox.fill")
                                .foregroundColor(.orange)
                                .font(.caption)
                        }
                    }
                }
            }
            
            Spacer()
        }
        .padding(.vertical, 4)
    }
    
    private func highlightedText(_ text: String, searchText: String) -> AttributedString {
        var attributedString = AttributedString(text)
        
        if !searchText.isEmpty {
            let range = text.range(of: searchText, options: .caseInsensitive)
            if let range = range {
                let nsRange = NSRange(range, in: text)
                if let attributedRange = Range(nsRange, in: attributedString) {
                    attributedString[attributedRange].backgroundColor = .yellow
                }
            }
        }
        
        return attributedString
    }
}

#Preview {
    SearchView().environment(\.managedObjectContext, PersistenceController.preview.container.viewContext)
}