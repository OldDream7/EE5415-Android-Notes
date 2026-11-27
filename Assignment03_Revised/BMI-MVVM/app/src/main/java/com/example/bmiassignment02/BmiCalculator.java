package com.example.bmiassignment02;  // 【逐行】声明当前包名；保持与本项目 Java 目录及类的相互引用一致。
/**
 * 【AS3 新增 / Model】将 AS2 的检查、公式和分类从 Activity 移到独立模型。 getAdultCategory / getChildCategory 方法体直接来自带注释的
 * AS2，便于逐段对照。 【考试修改点】公式或阈值改这里，页面排版改 XML，按钮行为仍从 MainActivity 查找。
 */
public final class BmiCalculator {  // 【逐行】定义 BmiCalculator；集中保存从 AS2 迁移的校验、公式与分类规则。
    public static final class Calculation {  // 【逐行】定义 Calculation；保存一份校验结果，字段 final 表示创建后不再赋新值。
        public final double height, weight, bmi;  // 【逐行】声明 bmi：未按显示位数截断的 BMI；先保留字段/局部变量，稍后在对应位置赋值。
        public final int age, error;  // 【逐行】声明 error：错误资源编号（0 表示成功）；先保留字段/局部变量，稍后在对应位置赋值。
        public final String gender;  // 【逐行】声明 gender：性别英文标识；先保留字段/局部变量，稍后在对应位置赋值。

        Calculation(double h, double w, int a, String g, int e) {  // 【逐行】构造计算对象：h/w/a/g 是身高、体重、年龄、性别，e 是错误资源码。
            height = h;  // 【逐行】把传入身高保存为身高（厘米）。
            weight = w;  // 【逐行】把传入体重保存为体重（公斤）。
            age = a;  // 【逐行】把传入年龄保存为整数年龄。
            gender = g;  // 【逐行】把传入性别保存为性别英文标识。
            error = e;  // 【逐行】把错误码或捕获的异常（由所在位置决定）保存为错误资源编号（0 表示成功）。
            // 【继承 AS2 / 公式】BMI = kg / m²；输入厘米先除以 100。改单位要同步 XML 提示。
            double heightInMeters = height / 100.0;  // 【逐行】把身高厘米除以 100，得到公式需要的米；100.0 保证浮点运算。
            bmi = error == 0 ? weight / (heightInMeters * heightInMeters) : 0;  // 【逐行】用公斤体重除以米制身高平方得到 BMI；错误结果使用 0 占位，不展示为成功。
        }
    }

    public static Calculation calculate(  // 【逐行】定义 calculate：接收输入并安排校验、计算；AS5 还会先保存数据库再发布结果。
            String heightStr, String weightStr, String ageStr, String gender) {  // 【逐行】输入参数仍为原三个文本和性别标识，稍后才解析数值。
        if (heightStr.isEmpty() || weightStr.isEmpty() || ageStr.isEmpty())  // 【逐行】判断：任一必填输入为空就返回错误。
            return error(R.string.error_empty);  // 【逐行】返回字符串资源编号 error_empty)，由界面按当前语言取文字。
        if (gender == null) return error(R.string.error_gender);  // 【逐行】判断：没有选择性别时返回错误。
        double height, weight;  // 【逐行】声明 weight：体重（公斤）；先保留字段/局部变量，稍后在对应位置赋值。
        int age;  // 【逐行】声明 age：整数年龄；先保留字段/局部变量，稍后在对应位置赋值。
        // 【继承 AS2 / 常见错误】parseInt 不能接收小数年龄；catch 将非法文本转成资源错误码。
        try {  // 【逐行】进入受保护的操作；转换或 I/O 失败会进入相应 catch。
            height = Double.parseDouble(heightStr);  // 【逐行】把输入文本解析为 double；非法文本会触发 NumberFormatException。
            weight = Double.parseDouble(weightStr);  // 【逐行】把输入文本解析为 double；非法文本会触发 NumberFormatException。
            age = Integer.parseInt(ageStr);  // 【逐行】把年龄或日期文本解析为整数；小数年龄不会被当成合法整数。
        } catch (NumberFormatException e) {  // 【逐行】捕获 NumberFormatException e；把失败转成调用层可显示的结果。
            return error(R.string.error_number);  // 【逐行】返回字符串资源编号 error_number)，由界面按当前语言取文字。
        }
        // 【AS3 必要边界修复】原 AS2 只检查 <=0，不能拦截 NaN/Infinity。
        // 保留 API 21 支持，因此使用 isNaN/isInfinite，不提高 minSdk。
        if (height <= 0  // 【逐行】条件判断 height <= 0；成立时执行本分支。
                || weight <= 0  // 【逐行】补充“或者”的条件：任一项成立即可命中。
                || age <= 0  // 【逐行】补充“或者”的条件：任一项成立即可命中。
                || Double.isNaN(height)  // 【逐行】补充“或者”的条件：任一项成立即可命中。
                || Double.isInfinite(height)  // 【逐行】补充“或者”的条件：任一项成立即可命中。
                || Double.isNaN(weight)  // 【逐行】补充“或者”的条件：任一项成立即可命中。
                || Double.isInfinite(weight)) return error(R.string.error_positive);  // 【逐行】补充“或者”的条件：任一项成立即可命中。
        if (age < 6) return error(R.string.error_age);  // 【逐行】判断：6 岁以下没有原儿童表支持，不能继续分类。
        Calculation result = new Calculation(height, weight, age, gender, 0);  // 【逐行】创建Calculation 并保存为本次计算结果；后续复用该对象。
        if (Double.isNaN(result.bmi) || Double.isInfinite(result.bmi) || result.bmi <= 0)  // 【逐行】条件判断 Double.isNaN(result.bmi) || Double.isInfinite(result.bmi) || result.bmi <= 0；成立时执行本分支。
            return error(R.string.error_positive);  // 【逐行】返回字符串资源编号 error_positive)，由界面按当前语言取文字。
        return result;  // 【逐行】将本次计算结果返回给调用者。
    }

    private static Calculation error(int resource) {  // 【逐行】辅助方法：用字符串资源编号构造失败结果。
        return new Calculation(0, 0, 0, null, resource);  // 【逐行】创建并返回结果对象；各参数按构造方法顺序传入。
    }
    // 【从 AS2 迁移的修改点】成人标准 18.5、23、25，注意 < 与 <= 的边界。
    // 保留原 AS2 的方法体；显示两位小数不会改变参与比较的数值。
    public static String getAdultCategory(double bmi) {  // 【逐行】定义 getAdultCategory：根据原 AS2 成人阈值返回分类英文标识。

        if (bmi < 18.5) {  // 【逐行】条件判断 bmi < 18.5；成立时执行本分支。
            return "Underweight";  // 【逐行】返回分类英文标识 "Underweight"；AS3 起在展示层映射为中文或英文。

        } else if (bmi < 23.0) {  // 【逐行】条件判断 bmi < 23.0；成立时执行本分支。
            return "Normal Range";  // 【逐行】返回分类英文标识 "Normal Range"；AS3 起在展示层映射为中文或英文。

        } else if (bmi < 25.0) {  // 【逐行】条件判断 bmi < 25.0；成立时执行本分支。
            return "Overweight";  // 【逐行】返回分类英文标识 "Overweight"；AS3 起在展示层映射为中文或英文。

        } else {  // 【逐行】前面的条件不成立时进入这个备选分支。
            return "Obese";  // 【逐行】返回分类英文标识 "Obese"；AS3 起在展示层映射为中文或英文。
        }
    }
    // 【从 AS2 迁移的代码关联】先选性别，再按整数年龄选 switch 行。
    // 一行四个类别上限，修改表格时要同步男/女两张表和不支持年龄的处理。
    public static String getChildCategory(int age, String gender, double bmi) {  // 【逐行】定义 getChildCategory：按年龄、性别对应的原 AS2 表格返回儿童分类。

        double severeUnder;  // 【逐行】声明 severeUnder：严重过轻类别上限；先保留字段/局部变量，稍后在对应位置赋值。
        double under;  // 【逐行】声明 under：过轻类别上限；先保留字段/局部变量，稍后在对应位置赋值。
        double acceptable;  // 【逐行】声明 acceptable：正常儿童体重类别上限；先保留字段/局部变量，稍后在对应位置赋值。
        double overweight;  // 【逐行】声明 overweight：过重类别上限；先保留字段/局部变量，稍后在对应位置赋值。

        if (gender.equals("Male")) {  // 【逐行】条件判断 gender.equals("Male")；成立时执行本分支。

            switch (age) {  // 【逐行】根据 age 选择对应分支，后面各 case 给出具体处理。
                case 6:  // 【逐行】选择 6 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 12.8;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 12.8；此数值继承原 AS2 表格。
                    under = 13.1;  // 【逐行】设置当前年龄和性别的过轻类别上限为 13.1；此数值继承原 AS2 表格。
                    acceptable = 18.8;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 18.8；此数值继承原 AS2 表格。
                    overweight = 21.4;  // 【逐行】设置当前年龄和性别的过重类别上限为 21.4；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 7:  // 【逐行】选择 7 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 13.0;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 13.0；此数值继承原 AS2 表格。
                    under = 13.3;  // 【逐行】设置当前年龄和性别的过轻类别上限为 13.3；此数值继承原 AS2 表格。
                    acceptable = 19.8;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 19.8；此数值继承原 AS2 表格。
                    overweight = 23.0;  // 【逐行】设置当前年龄和性别的过重类别上限为 23.0；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 8:  // 【逐行】选择 8 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 13.2;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 13.2；此数值继承原 AS2 表格。
                    under = 13.6;  // 【逐行】设置当前年龄和性别的过轻类别上限为 13.6；此数值继承原 AS2 表格。
                    acceptable = 20.9;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 20.9；此数值继承原 AS2 表格。
                    overweight = 24.6;  // 【逐行】设置当前年龄和性别的过重类别上限为 24.6；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 9:  // 【逐行】选择 9 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 13.5;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 13.5；此数值继承原 AS2 表格。
                    under = 13.8;  // 【逐行】设置当前年龄和性别的过轻类别上限为 13.8；此数值继承原 AS2 表格。
                    acceptable = 21.8;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 21.8；此数值继承原 AS2 表格。
                    overweight = 26.0;  // 【逐行】设置当前年龄和性别的过重类别上限为 26.0；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 10:  // 【逐行】选择 10 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 13.8;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 13.8；此数值继承原 AS2 表格。
                    under = 14.1;  // 【逐行】设置当前年龄和性别的过轻类别上限为 14.1；此数值继承原 AS2 表格。
                    acceptable = 22.7;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 22.7；此数值继承原 AS2 表格。
                    overweight = 27.3;  // 【逐行】设置当前年龄和性别的过重类别上限为 27.3；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 11:  // 【逐行】选择 11 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 14.1;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 14.1；此数值继承原 AS2 表格。
                    under = 14.5;  // 【逐行】设置当前年龄和性别的过轻类别上限为 14.5；此数值继承原 AS2 表格。
                    acceptable = 23.6;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 23.6；此数值继承原 AS2 表格。
                    overweight = 28.3;  // 【逐行】设置当前年龄和性别的过重类别上限为 28.3；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 12:  // 【逐行】选择 12 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 14.4;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 14.4；此数值继承原 AS2 表格。
                    under = 14.8;  // 【逐行】设置当前年龄和性别的过轻类别上限为 14.8；此数值继承原 AS2 表格。
                    acceptable = 24.3;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 24.3；此数值继承原 AS2 表格。
                    overweight = 29.2;  // 【逐行】设置当前年龄和性别的过重类别上限为 29.2；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 13:  // 【逐行】选择 13 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 14.7;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 14.7；此数值继承原 AS2 表格。
                    under = 15.1;  // 【逐行】设置当前年龄和性别的过轻类别上限为 15.1；此数值继承原 AS2 表格。
                    acceptable = 25.0;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 25.0；此数值继承原 AS2 表格。
                    overweight = 30.0;  // 【逐行】设置当前年龄和性别的过重类别上限为 30.0；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 14:  // 【逐行】选择 14 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 15.0;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 15.0；此数值继承原 AS2 表格。
                    under = 15.4;  // 【逐行】设置当前年龄和性别的过轻类别上限为 15.4；此数值继承原 AS2 表格。
                    acceptable = 25.5;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 25.5；此数值继承原 AS2 表格。
                    overweight = 30.6;  // 【逐行】设置当前年龄和性别的过重类别上限为 30.6；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 15:  // 【逐行】选择 15 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 15.3;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 15.3；此数值继承原 AS2 表格。
                    under = 15.8;  // 【逐行】设置当前年龄和性别的过轻类别上限为 15.8；此数值继承原 AS2 表格。
                    acceptable = 26.1;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 26.1；此数值继承原 AS2 表格。
                    overweight = 31.2;  // 【逐行】设置当前年龄和性别的过重类别上限为 31.2；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 16:  // 【逐行】选择 16 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 15.6;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 15.6；此数值继承原 AS2 表格。
                    under = 16.1;  // 【逐行】设置当前年龄和性别的过轻类别上限为 16.1；此数值继承原 AS2 表格。
                    acceptable = 26.5;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 26.5；此数值继承原 AS2 表格。
                    overweight = 31.7;  // 【逐行】设置当前年龄和性别的过重类别上限为 31.7；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 17:  // 【逐行】选择 17 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 15.9;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 15.9；此数值继承原 AS2 表格。
                    under = 16.3;  // 【逐行】设置当前年龄和性别的过轻类别上限为 16.3；此数值继承原 AS2 表格。
                    acceptable = 27.0;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 27.0；此数值继承原 AS2 表格。
                    overweight = 32.1;  // 【逐行】设置当前年龄和性别的过重类别上限为 32.1；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 18:  // 【逐行】选择 18 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 16.1;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 16.1；此数值继承原 AS2 表格。
                    under = 16.6;  // 【逐行】设置当前年龄和性别的过轻类别上限为 16.6；此数值继承原 AS2 表格。
                    acceptable = 27.4;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 27.4；此数值继承原 AS2 表格。
                    overweight = 32.4;  // 【逐行】设置当前年龄和性别的过重类别上限为 32.4；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                default:  // 【逐行】没有任何 case 匹配时使用此分支，处理不支持的情况。
                    return "Unsupported Age";  // 【逐行】返回分类英文标识 "Unsupported Age"；AS3 起在展示层映射为中文或英文。
            }

        } else {  // 【逐行】前面的条件不成立时进入这个备选分支。

            switch (age) {  // 【逐行】根据 age 选择对应分支，后面各 case 给出具体处理。
                case 6:  // 【逐行】选择 6 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 12.6;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 12.6；此数值继承原 AS2 表格。
                    under = 12.8;  // 【逐行】设置当前年龄和性别的过轻类别上限为 12.8；此数值继承原 AS2 表格。
                    acceptable = 18.3;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 18.3；此数值继承原 AS2 表格。
                    overweight = 20.5;  // 【逐行】设置当前年龄和性别的过重类别上限为 20.5；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 7:  // 【逐行】选择 7 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 12.8;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 12.8；此数值继承原 AS2 表格。
                    under = 13.1;  // 【逐行】设置当前年龄和性别的过轻类别上限为 13.1；此数值继承原 AS2 表格。
                    acceptable = 19.1;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 19.1；此数值继承原 AS2 表格。
                    overweight = 21.8;  // 【逐行】设置当前年龄和性别的过重类别上限为 21.8；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 8:  // 【逐行】选择 8 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 13.1;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 13.1；此数值继承原 AS2 表格。
                    under = 13.4;  // 【逐行】设置当前年龄和性别的过轻类别上限为 13.4；此数值继承原 AS2 表格。
                    acceptable = 20.1;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 20.1；此数值继承原 AS2 表格。
                    overweight = 23.1;  // 【逐行】设置当前年龄和性别的过重类别上限为 23.1；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 9:  // 【逐行】选择 9 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 13.4;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 13.4；此数值继承原 AS2 表格。
                    under = 13.7;  // 【逐行】设置当前年龄和性别的过轻类别上限为 13.7；此数值继承原 AS2 表格。
                    acceptable = 21.0;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 21.0；此数值继承原 AS2 表格。
                    overweight = 24.4;  // 【逐行】设置当前年龄和性别的过重类别上限为 24.4；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 10:  // 【逐行】选择 10 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 13.7;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 13.7；此数值继承原 AS2 表格。
                    under = 14.1;  // 【逐行】设置当前年龄和性别的过轻类别上限为 14.1；此数值继承原 AS2 表格。
                    acceptable = 21.9;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 21.9；此数值继承原 AS2 表格。
                    overweight = 25.6;  // 【逐行】设置当前年龄和性别的过重类别上限为 25.6；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 11:  // 【逐行】选择 11 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 14.1;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 14.1；此数值继承原 AS2 表格。
                    under = 14.4;  // 【逐行】设置当前年龄和性别的过轻类别上限为 14.4；此数值继承原 AS2 表格。
                    acceptable = 22.7;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 22.7；此数值继承原 AS2 表格。
                    overweight = 26.6;  // 【逐行】设置当前年龄和性别的过重类别上限为 26.6；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 12:  // 【逐行】选择 12 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 14.4;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 14.4；此数值继承原 AS2 表格。
                    under = 14.8;  // 【逐行】设置当前年龄和性别的过轻类别上限为 14.8；此数值继承原 AS2 表格。
                    acceptable = 23.4;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 23.4；此数值继承原 AS2 表格。
                    overweight = 27.5;  // 【逐行】设置当前年龄和性别的过重类别上限为 27.5；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 13:  // 【逐行】选择 13 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 14.8;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 14.8；此数值继承原 AS2 表格。
                    under = 15.2;  // 【逐行】设置当前年龄和性别的过轻类别上限为 15.2；此数值继承原 AS2 表格。
                    acceptable = 24.0;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 24.0；此数值继承原 AS2 表格。
                    overweight = 28.3;  // 【逐行】设置当前年龄和性别的过重类别上限为 28.3；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 14:  // 【逐行】选择 14 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 15.1;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 15.1；此数值继承原 AS2 表格。
                    under = 15.5;  // 【逐行】设置当前年龄和性别的过轻类别上限为 15.5；此数值继承原 AS2 表格。
                    acceptable = 24.6;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 24.6；此数值继承原 AS2 表格。
                    overweight = 28.9;  // 【逐行】设置当前年龄和性别的过重类别上限为 28.9；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 15:  // 【逐行】选择 15 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 15.4;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 15.4；此数值继承原 AS2 表格。
                    under = 15.8;  // 【逐行】设置当前年龄和性别的过轻类别上限为 15.8；此数值继承原 AS2 表格。
                    acceptable = 25.0;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 25.0；此数值继承原 AS2 表格。
                    overweight = 29.4;  // 【逐行】设置当前年龄和性别的过重类别上限为 29.4；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 16:  // 【逐行】选择 16 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 15.7;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 15.7；此数值继承原 AS2 表格。
                    under = 16.1;  // 【逐行】设置当前年龄和性别的过轻类别上限为 16.1；此数值继承原 AS2 表格。
                    acceptable = 25.4;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 25.4；此数值继承原 AS2 表格。
                    overweight = 29.7;  // 【逐行】设置当前年龄和性别的过重类别上限为 29.7；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 17:  // 【逐行】选择 17 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 15.9;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 15.9；此数值继承原 AS2 表格。
                    under = 16.3;  // 【逐行】设置当前年龄和性别的过轻类别上限为 16.3；此数值继承原 AS2 表格。
                    acceptable = 25.7;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 25.7；此数值继承原 AS2 表格。
                    overweight = 30.0;  // 【逐行】设置当前年龄和性别的过重类别上限为 30.0；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                case 18:  // 【逐行】选择 18 岁对应的一行儿童阈值；随后 break 防止落到下一年龄。
                    severeUnder = 16.1;  // 【逐行】设置当前年龄和性别的严重过轻类别上限为 16.1；此数值继承原 AS2 表格。
                    under = 16.5;  // 【逐行】设置当前年龄和性别的过轻类别上限为 16.5；此数值继承原 AS2 表格。
                    acceptable = 25.9;  // 【逐行】设置当前年龄和性别的正常儿童体重类别上限为 25.9；此数值继承原 AS2 表格。
                    overweight = 30.3;  // 【逐行】设置当前年龄和性别的过重类别上限为 30.3；此数值继承原 AS2 表格。
                    break;  // 【逐行】结束当前 switch 分支，避免继续执行下一年龄或类别。

                default:  // 【逐行】没有任何 case 匹配时使用此分支，处理不支持的情况。
                    return "Unsupported Age";  // 【逐行】返回分类英文标识 "Unsupported Age"；AS3 起在展示层映射为中文或英文。
            }
        }

        // 从低到高判断，命中一档就返回，超过最后上限即为严重过重。
        // 分类文字还会传入 applyResultStyle 控制颜色，修改类别名称要同步那里。
        if (bmi <= severeUnder) {  // 【逐行】条件判断 bmi <= severeUnder；成立时执行本分支。

            return "Severely Underweight";  // 【逐行】返回分类英文标识 "Severely Underweight"；AS3 起在展示层映射为中文或英文。

        } else if (bmi <= under) {  // 【逐行】条件判断 bmi <= under；成立时执行本分支。

            return "Underweight";  // 【逐行】返回分类英文标识 "Underweight"；AS3 起在展示层映射为中文或英文。

        } else if (bmi <= acceptable) {  // 【逐行】条件判断 bmi <= acceptable；成立时执行本分支。

            return "Acceptable Weight";  // 【逐行】返回分类英文标识 "Acceptable Weight"；AS3 起在展示层映射为中文或英文。

        } else if (bmi <= overweight) {  // 【逐行】条件判断 bmi <= overweight；成立时执行本分支。

            return "Overweight";  // 【逐行】返回分类英文标识 "Overweight"；AS3 起在展示层映射为中文或英文。

        } else {  // 【逐行】前面的条件不成立时进入这个备选分支。

            return "Severely Overweight";  // 【逐行】返回分类英文标识 "Severely Overweight"；AS3 起在展示层映射为中文或英文。
        }
    }
}
