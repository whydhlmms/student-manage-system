#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
生成学籍管理系统初始化数据SQL
"""

import random
import hashlib

# 姓氏列表
surnames = [
    '王', '李', '张', '刘', '陈', '杨', '赵', '黄', '周', '吴',
    '徐', '孙', '胡', '朱', '高', '林', '何', '郭', '马', '罗',
    '梁', '宋', '郑', '谢', '韩', '唐', '冯', '于', '董', '萧',
    '程', '曹', '袁', '邓', '许', '傅', '沈', '曾', '彭', '吕'
]

# 男生名字
male_names = [
    '伟', '强', '磊', '洋', '勇', '军', '杰', '涛', '明', '超',
    '辉', '鹏', '华', '飞', '鑫', '波', '斌', '宇', '浩', '凯',
    '健', '俊', '帆', '阳', '泽', '博', '轩', '晨', '睿', '航',
    '昊', '翔', '龙', '峰', '志', '远', '哲', '文', '瑞', '源'
]

# 女生名字
female_names = [
    '芳', '娜', '敏', '静', '丽', '艳', '娟', '霞', '秀', '桂',
    '英', '慧', '玲', '萍', '红', '琴', '婷', '雪', '倩', '琳',
    '欣', '颖', '佳', '悦', '璐', '瑶', '萱', '琪', '薇', '涵',
    '雅', '菲', '玲', '晶', '华', '蕾', '妍', '茜', '楠', '怡'
]

# 地址前缀
address_prefixes = [
    '四川省成都市', '四川省南充市', '四川省绵阳市', '四川省德阳市',
    '四川省宜宾市', '四川省泸州市', '四川省达州市', '四川省乐山市',
    '四川省内江市', '四川省自贡市', '四川省眉山市', '四川省广安市',
    '四川省遂宁市', '四川省广元市', '四川省雅安市', '四川省巴中市',
    '四川省资阳市', '重庆市渝中区', '重庆市江北区', '重庆市沙坪坝区'
]

# 地址后缀
address_suffixes = [
    '人民南路123号', '建设路456号', '解放路789号', '中山路321号',
    '文化路654号', '学府路987号', '和平路111号', '幸福路222号',
    '朝阳路333号', '光明路444号', '东大街555号', '西大街666号',
    '南大街777号', '北大街888号', '中心路999号', '友谊路101号',
    '团结路202号', '前进路303号', '胜利街404号', '红旗街505号'
]

def generate_name(gender):
    """生成姓名"""
    surname = random.choice(surnames)
    if gender == 1:  # 男
        # 1-2个字的名字
        if random.random() < 0.5:
            given = random.choice(male_names)
        else:
            given = random.choice(male_names) + random.choice(male_names)
    else:  # 女
        if random.random() < 0.5:
            given = random.choice(female_names)
        else:
            given = random.choice(female_names) + random.choice(female_names)
    return surname + given

def generate_id_card(birth_year, gender):
    """生成18位身份证号（简化版，不校验）"""
    # 地区码（6位）- 四川的
    area_codes = [
        '510100', '510104', '510105', '510106', '510107',
        '511300', '511302', '511303', '510700', '510703',
        '510600', '510603', '511500', '511502', '510500',
        '510502', '511700', '511702', '511100', '511102'
    ]
    area = random.choice(area_codes)
    
    # 出生日期（8位）
    month = random.randint(1, 12)
    day = random.randint(1, 28)  # 简化，都用28天以内
    birth = f"{birth_year}{month:02d}{day:02d}"
    
    # 顺序码（3位）- 最后一位奇数男，偶数女
    seq = random.randint(100, 998)
    if gender == 1 and seq % 2 == 0:
        seq += 1
    elif gender == 0 and seq % 2 == 1:
        seq -= 1
    
    # 校验码（1位）- 简化，随机
    check = random.choice(['0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'X'])
    
    return f"{area}{birth}{seq:03d}{check}"

def generate_address():
    """生成地址"""
    prefix = random.choice(address_prefixes)
    suffix = random.choice(address_suffixes)
    return prefix + suffix

def calculate_age(birth_year):
    """计算年龄（2025年为基准）"""
    return 2025 - birth_year

def generate_colleges():
    """生成学院数据"""
    colleges = [
        (1, '计算机学院', '张院长'),
        (2, '文学院', '李院长'),
        (3, '理学院', '王院长'),
        (4, '外国语学院', '赵院长'),
        (5, '经济管理学院', '刘院长'),
    ]
    return colleges

def generate_classes():
    """生成班级数据"""
    classes = []
    class_id = 1
    
    # 计算机学院（9个班）
    # 2022级
    classes.append((class_id, 1, '计科2201班', '2022级', '计算机科学与技术', '陈老师'))
    class_id += 1
    # 2023级
    classes.append((class_id, 1, '计科2301班', '2023级', '计算机科学与技术', '林老师'))
    class_id += 1
    # 2024级（6个班）
    classes.append((class_id, 1, '网安2401班', '2024级', '网络空间安全', '周老师'))
    class_id += 1
    classes.append((class_id, 1, '网安2402班', '2024级', '网络空间安全', '吴老师'))
    class_id += 1
    classes.append((class_id, 1, '计科2401班', '2024级', '计算机科学与技术', '郑老师'))
    class_id += 1
    classes.append((class_id, 1, '计科2402班', '2024级', '计算机科学与技术', '孙老师'))
    class_id += 1
    classes.append((class_id, 1, '软工2401班', '2024级', '软件工程', '冯老师'))
    class_id += 1
    classes.append((class_id, 1, '软工2402班', '2024级', '软件工程', '曹老师'))
    class_id += 1
    # 2025级
    classes.append((class_id, 1, '计科2501班', '2025级', '计算机科学与技术', '袁老师'))
    class_id += 1
    
    # 其他学院（每个学院4个班）
    other_colleges = [
        (2, '文学院', '汉语言文学', '04', ['刘老师', '黄老师', '朱老师', '何老师']),
        (3, '理学院', '数学与应用数学', '05', ['马老师', '罗老师', '梁老师', '宋老师']),
        (4, '外国语学院', '英语', '06', ['谢老师', '韩老师', '唐老师', '许老师']),
        (5, '经济管理学院', '工商管理', '07', ['郭老师', '沈老师', '曾老师', '彭老师']),
    ]
    
    grades = ['2022级', '2023级', '2024级', '2025级']
    grade_nums = ['22', '23', '24', '25']
    
    for college_id, college_name, major, major_code, teachers in other_colleges:
        for i, (grade, grade_num) in enumerate(zip(grades, grade_nums)):
            class_name = f"{major_code}{grade_num}01班"
            # 专业简称
            if major == '汉语言文学':
                short_name = '中文'
            elif major == '数学与应用数学':
                short_name = '数应'
            elif major == '英语':
                short_name = '英语'
            elif major == '工商管理':
                short_name = '工管'
            else:
                short_name = major
            
            class_name = f"{short_name}{grade_num}01班"
            classes.append((class_id, college_id, class_name, grade, major, teachers[i]))
            class_id += 1
    
    return classes

def generate_students(classes):
    """生成学生数据"""
    students = []
    student_id = 1
    
    # 专业代码映射
    major_codes = {
        '计算机科学与技术': '01',
        '软件工程': '02',
        '网络空间安全': '03',
        '汉语言文学': '04',
        '数学与应用数学': '05',
        '英语': '06',
        '工商管理': '07',
    }
    
    for class_id, college_id, class_name, grade, major, head_teacher in classes:
        # 入学年份
        grade_year = int(grade.replace('级', ''))
        
        # 专业代码
        major_code = major_codes.get(major, '00')
        
        # 每个班30人，男女各15人
        for i in range(30):
            # 性别：前15男，后15女
            gender = 1 if i < 15 else 0
            
            # 学号：入学年份(4) + 专业代码(2) + 序号(2)
            # 注意：序号需要根据班级调整，避免重复
            # 简化：每个班从01开始
            stu_no = f"{grade_year}{major_code}{i+1:02d}"
            
            # 但这样不同班级学号会重复，需要更复杂的处理
            # 实际上每个专业每个年级的班级序号应该连续
            # 这里简化处理，根据班级在专业中的位置
            pass
    
    # 重新生成，确保学号唯一
    # 按专业+年级分组
    from collections import defaultdict
    major_grade_classes = defaultdict(list)
    for cls in classes:
        key = (cls[4], cls[3])  # major, grade
        major_grade_classes[key].append(cls)
    
    student_id = 1
    for (major, grade), cls_list in major_grade_classes.items():
        grade_year = int(grade.replace('级', ''))
        major_code = major_codes.get(major, '00')
        
        # 每个专业每个年级的学生序号连续
        student_num = 1
        for cls in cls_list:
            class_id, college_id, class_name, grade_name, major_name, head_teacher = cls
            
            for i in range(30):
                gender = 1 if i < 15 else 0
                stu_no = f"{grade_year}{major_code}{student_num:02d}"
                student_num += 1
                
                name = generate_name(gender)
                
                # 出生年份：根据年级推算，大概18-20岁
                birth_year = grade_year - 18 - random.randint(0, 2)
                age = calculate_age(birth_year)
                
                id_card = generate_id_card(birth_year, gender)
                address = generate_address()
                
                students.append((
                    student_id, stu_no, name, id_card, address,
                    gender, age, class_id, college_id
                ))
                student_id += 1
    
    return students

def generate_admin():
    """生成管理员数据"""
    # 密码：admin123，MD5加密
    password = hashlib.md5('admin123'.encode()).hexdigest()
    return [(1, 'admin', password, '系统管理员', None, '13800138000')]

def main():
    """主函数"""
    random.seed(42)  # 固定随机种子，保证每次生成一致
    
    colleges = generate_colleges()
    classes = generate_classes()
    students = generate_students(classes)
    admins = generate_admin()
    
    # 生成SQL
    sql_lines = []
    sql_lines.append('-- ============================================')
    sql_lines.append('-- 学籍管理系统 - 初始化数据')
    sql_lines.append('-- ============================================')
    sql_lines.append('')
    sql_lines.append('USE student_manage;')
    sql_lines.append('')
    
    # 管理员
    sql_lines.append('-- 管理员账号')
    sql_lines.append('INSERT INTO admin (admin_id, username, password, real_name, avatar_path, phone) VALUES')
    values = []
    for admin_id, username, password, real_name, avatar_path, phone in admins:
        avatar_str = f"'{avatar_path}'" if avatar_path else 'NULL'
        phone_str = f"'{phone}'" if phone else 'NULL'
        values.append(f"({admin_id}, '{username}', '{password}', '{real_name}', {avatar_str}, {phone_str})")
    sql_lines.append(',\n'.join(values) + ';')
    sql_lines.append('')
    
    # 学院
    sql_lines.append('-- 学院数据')
    sql_lines.append('INSERT INTO college (college_id, college_name, director) VALUES')
    values = []
    for college_id, college_name, director in colleges:
        values.append(f"({college_id}, '{college_name}', '{director}')")
    sql_lines.append(',\n'.join(values) + ';')
    sql_lines.append('')
    
    # 班级
    sql_lines.append('-- 班级数据')
    sql_lines.append('INSERT INTO class_info (class_id, college_id, class_name, grade, major, head_teacher, max_num) VALUES')
    values = []
    for class_id, college_id, class_name, grade, major, head_teacher in classes:
        values.append(f"({class_id}, {college_id}, '{class_name}', '{grade}', '{major}', '{head_teacher}', 30)")
    sql_lines.append(',\n'.join(values) + ';')
    sql_lines.append('')
    
    # 学生数据（分批插入，每批100条）
    sql_lines.append('-- 学生数据')
    batch_size = 100
    for i in range(0, len(students), batch_size):
        batch = students[i:i+batch_size]
        sql_lines.append(f'-- 第 {i//batch_size + 1} 批')
        sql_lines.append('INSERT INTO student (student_id, stu_no, name, id_card, address, gender, age, class_id, college_id) VALUES')
        values = []
        for stu in batch:
            student_id, stu_no, name, id_card, address, gender, age, class_id, college_id = stu
            values.append(
                f"({student_id}, '{stu_no}', '{name}', '{id_card}', '{address}', {gender}, {age}, {class_id}, {college_id})"
            )
        sql_lines.append(',\n'.join(values) + ';')
        sql_lines.append('')
    
    # 写入文件
    output_file = '/home/user/.super_doubao/super-doubao-runtime/workspace/student-manage-system/sql/data.sql'
    with open(output_file, 'w', encoding='utf-8') as f:
        f.write('\n'.join(sql_lines))
    
    print(f"初始化数据SQL已生成：{output_file}")
    print(f"学院数：{len(colleges)}")
    print(f"班级数：{len(classes)}")
    print(f"学生数：{len(students)}")
    print(f"管理员数：{len(admins)}")

if __name__ == '__main__':
    main()
