package db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.TemplateType;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.config.rules.DbColumnType;
import org.apache.ibatis.type.JdbcType;

import java.util.Collections;

public class MyBatisPlusGenerator {
    public static void main(String[] args) {
        String userName = "数据库用户名";
        String password = "数据库密码";
        String serverInfo = "服务器ip地址:3306";
        String targetModuleNamePath = "/";
        String dbName = "ai-pan";
        String[] tables = {
                "account", "file","account_file","file_chunk",
                "file_suffix","file_type", "share", "share_file", "storage"
        };
        // 使⽤ FastAutoGenerator 快速配置代码⽣成器
        FastAutoGenerator.create("jdbc:mysql://" + serverInfo + "/" + dbName
                        + "?useUnicode=true&characterEncoding=utf-8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&tinyInt1isBit=true", userName, password)
                        .globalConfig(builder -> {
                            builder.author("mason") // 设置作者
                                    .commentDate("yyyy-MM-dd")
                                    .enableSpringdoc()
                                    .disableOpenDir() //禁⽌打开输出⽬录
                                    .dateType(DateType.ONLY_DATE) //定义⽣成的实体类中⽇期类型 DateType.ONLY_DATE 默认值: DateType.TIME_PACK
                                    .outputDir(System.getProperty("user.dir") +
                                            targetModuleNamePath + "/src/main/java"); // 指定输出⽬录
                        })
                        .packageConfig(builder -> {
                            builder.parent("cn.wszhu") // ⽗包模块名
                                    .entity("model") //Entity 包名 默认值:entity
                                    .mapper("mapper") //Mapper 包名 默认值:mapper
                                    .pathInfo(Collections.singletonMap(OutputFile.xml,
                                            System.getProperty("user.dir") + targetModuleNamePath + "/src/main/resources/mapper"));
// 设置mapperXml⽣成路,默认存放在mapper的xml下
                        })
                        .dataSourceConfig(builder -> {//Mysql下tinyint字段转换
                            builder.typeConvertHandler((globalConfig, typeRegistry, metaInfo) -> {
                            if (JdbcType.TINYINT == metaInfo.getJdbcType()) {
                                return DbColumnType.BOOLEAN;
                            }
                            return typeRegistry.getColumnType(metaInfo);
 });
                        })
                        .strategyConfig(builder -> {
                            builder.addInclude(tables) // 设置需要⽣成的表名 可变参数
                                    .entityBuilder()// Entity策略配置
                                    .enableFileOverride() // 开启⽣成Entity层⽂件覆盖
                                    .idType(IdType.ASSIGN_ID)//主键策略 雪花算法⾃动⽣成的id
                                    .enableLombok() //开启lombok
                                    .logicDeleteColumnName("del")// 说明逻辑删除是哪个字段
                                    .enableTableFieldAnnotation()// 属性加上注解说明
                                    .formatFileName("%sDO") //格式化⽣成的⽂件名称
                                    .controllerBuilder().disable()// Controller策略配置,这⾥不⽣成 Controller层
                                    .serviceBuilder().disable()// Service策略配置,这⾥不⽣成 Service层
                                    .mapperBuilder()// Mapper策略配置
                                    .enableFileOverride() // 开启⽣成Mapper层⽂件覆盖
                                    .formatMapperFileName("%sMapper")// 格式化Mapper⽂件名称
                                    .superClass(BaseMapper.class) //继承的⽗类
                                    .enableBaseResultMap() // 开启⽣成resultMap,
                                    .enableBaseColumnList() // 开启⽣成Sql⽚段
                                    .formatXmlFileName("%sMapper"); // 格式化xml⽂件名称
                        })
                        .templateConfig(builder -> {
                            // 不⽣成Controller

                            builder.disable(TemplateType.CONTROLLER,TemplateType.SERVICE,TemplateType.SERVICE_IMPL);
                        })
                        .execute(); // 执⾏⽣成
    }
}
