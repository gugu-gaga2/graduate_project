# -*- coding: utf-8 -*-
"""论文补充内容生成脚本"""
from docx import Document
from docx.shared import Pt
from docx.oxml.ns import qn

docx_path = r'D:\软金7班\graduate\code\smartcommunity\smartcommunity_admin\src\main\resources\lunwen\基于SpringBoot+Vue的智慧社区管理系统的设计与实现 - 副本.docx'

def generate_supplement():
    doc = Document()
    style = doc.styles['Normal']
    style.font.name = '宋体'
    style.font.size = Pt(12)
    style._element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
    
    doc.add_heading('论文补充内容', level=1)
    doc.add_paragraph('本文档包含需要添加到论文中的补充内容，请手动复制到对应章节。')
    
    # 一、概念模型设计补充
    doc.add_heading('一、4.2.1 概念模型设计补充', level=2)
    entities = [
        '（12）单元实体具有的属性：单元ID，楼栋ID，单元编号，单元名称，层数，每层户数，总户数，是否有电梯，状态。其中单元ID为主键。',
        '（13）服务分类实体具有的属性：分类ID，分类名称，分类编码，分类图标，排序，分类描述，状态。其中分类ID为主键。',
        '（14）工单流转记录实体具有的属性：记录ID，工单ID，操作人ID，操作人姓名，操作人类型，操作动作，原状态，新状态，备注，创建时间。其中记录ID为主键。',
    ]
    for e in entities:
        doc.add_paragraph(e)
    
    # 二、逻辑结构设计补充
    doc.add_heading('二、4.2.2 逻辑结构设计补充', level=2)
    relations = [
        '单元（单元ID，楼栋ID，单元编号，单元名称，层数，每层户数，总户数，是否有电梯，状态，创建时间，更新时间）。',
        '房屋租买记录（记录ID，合同编号，房屋ID，房屋编号，社区ID，客户ID，客户姓名，客户电话，交易类型，租赁月数，开始日期，结束日期，成交价格，付款方式，付款状态，状态，管理员ID，创建时间，更新时间）。',
        '服务分类（分类ID，分类名称，分类编码，分类图标，排序，分类描述，状态，创建时间，更新时间）。',
        '工单流转记录（记录ID，工单ID，操作人ID，操作人姓名，操作人类型，操作动作，原状态，新状态，备注，创建时间）。',
    ]
    for r in relations:
        doc.add_paragraph(r)
    
    # 三、数据库表结构补充
    doc.add_heading('三、数据库表结构补充', level=2)
    doc.add_paragraph('表4-11 单元表：单元表存储社区楼栋的单元信息，包含单元ID、楼栋ID、单元编号、单元名称、层数、每层户数、总户数、是否有电梯、状态等字段。')
    doc.add_paragraph('表4-12 房屋租买记录表：存储房屋租赁和购买记录，包含合同编号、房屋ID、客户ID、交易类型、租赁月数、成交价格、付款状态、状态等字段。')
    doc.add_paragraph('表4-13 服务分类表：存储周边服务分类信息，包含分类名称、分类编码、分类图标、排序、状态等字段。')
    doc.add_paragraph('表4-14 工单流转记录表：存储报修工单的状态变更记录，包含工单ID、操作人、操作动作、原状态、新状态等字段。')
    
    # 四、普通用户功能补充
    doc.add_heading('四、5.1 普通用户功能补充', level=2)
    doc.add_paragraph('5.1.6 房屋租买申请：用户可查看社区可租赁和出售的房屋列表，选择心仪房屋提交租赁或购买申请，等待管理员审核。')
    doc.add_paragraph('5.1.7 周边服务：用户可根据当前位置查看周边商户服务信息，支持按分类筛选和关键词搜索，系统计算用户与商户的距离并排序展示。')
    
    # 五、管理员功能补充
    doc.add_heading('五、5.2 管理员功能补充', level=2)
    doc.add_paragraph('5.2.7 房屋租买管理：查看房屋租赁和购买申请记录，审核申请，管理合同信息和付款状态。')
    doc.add_paragraph('5.2.8 周边服务管理：维护社区周边商户信息，包括商户名称、服务分类、位置坐标（经纬度）、营业时间等。')
    
    # 六、技术实现补充
    doc.add_heading('六、技术实现细节补充', level=2)
    doc.add_paragraph('JWT认证：密钥有效期24小时，签名算法HS256，Token包含userId、userName、role。')
    doc.add_paragraph('Druid连接池：初始连接6，最小空闲2，最大活跃20，最大等待60000毫秒。')
    doc.add_paragraph('分页实现：使用PageHelper插件，支持物理分页，返回PageInfo对象。')
    
    output_path = r'D:\软金7班\graduate\code\smartcommunity\论文补充内容.docx'
    doc.save(output_path)
    print(f"补充内容已保存到: {output_path}")

if __name__ == '__main__':
    generate_supplement()
