from docx import Document

docx_path = r'D:\软金7班\graduate\code\smartcommunity\smartcommunity_admin\src\main\resources\lunwen\基于SpringBoot+Vue的智慧社区管理系统的设计与实现 - 副本.docx'

doc = Document(docx_path)

# 获取所有段落
paragraphs = [p.text for p in doc.paragraphs]

# 保存到文件
output_path = r'D:\软金7班\graduate\code\smartcommunity\lunwen_content.txt'
with open(output_path, 'w', encoding='utf-8') as f:
    for i, p in enumerate(paragraphs):
        if p.strip():
            f.write(f"[{i}] {p}\n")

print(f"论文内容已保存到: {output_path}")
print(f"总段落数: {len(paragraphs)}")
