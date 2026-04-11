# 个人财务管理系统

#### 项目介绍
基于springboot+vue前后端分离的个人财务记账管理系统，系统包含管理员、用户角色，功能如下：
管理员：用户信息管理，收支类型管理，公告信息管理，个人信息，密码修改；
用户：注册，登录系统，首页（收入支出图表统计），银行卡号管理，收支类型查看，收支账单，心愿目标，备忘录，公告信息，修改个人信息，修改密码。

#### 软件架构
系统界面美观大方，功能丰富，使用了springboot、vue、elementUi、echarts等技术栈。
![输入图片说明](https://foruda.gitee.com/images/1692786413665131870/88152f3d_10351885.jpeg "技术架构图.jpg")

#### 项目截图

|  |  |
|---------------------|---------------------|
| ![输入图片说明](https://foruda.gitee.com/images/1692786542651552295/b61397e3_10351885.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1692786579752051756/0a3cc802_10351885.png "屏幕截图") |
|![输入图片说明](https://foruda.gitee.com/images/1692786609581909177/2df4efd8_10351885.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1692786633425270181/1d6f8f34_10351885.png "屏幕截图")|
| ![输入图片说明](https://foruda.gitee.com/images/1692786670717113210/f1e50579_10351885.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1692786700170649238/e73ec5f4_10351885.png "屏幕截图") |

#### 代码清理说明
已清理以下不需要的文件和类：
- 删除了 mysqldocument 包中的 MysqldocumentApplication.java（独立的启动类，与主程序冲突）
- 删除了 src/test/java 中的 CodeGenerator.java 和 CodeGenerator2.java（代码生成器，仅用于开发阶段）
- 删除了 src/test/java 中的 MysqldocumentApplicationTests.java（测试类，依赖已删除的类）

这些文件在生产环境中不需要，删除后项目结构更清晰，避免了潜在的启动冲突。
