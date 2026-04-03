## 项目启动 & 打包

### 1、开发环境
复制一份开发环境配置文件，将其后缀修改为 `local` 在其中进行配置，后续不提交到仓库中
```bash
cp src/main/resources/application-dev.yml src/main/resources/application-local.yml
```

#### 启动
指定以 `local` 环境启动
```bash
mvn spring-boot:run -Plocal
```

### 2、生产环境

#### 打包
构建 `jar` 
```bash
mvn package
```

#### 配置

- 将打出的 `jar` 包与 `application.yml` 与 `application-prod.yml` 文件上传服务器，放在同层级下

#### 启动

```bash
java -jar -Dspring.profiles.active=prod demo-0.0.1-SNAPSHOT.jar
```

## 应用配置

`src/main/resources/application-[*].yml`

```yaml
application-config:
  # 超级管理员账号名,可获得后台所有权限
  superadmin: 1
  # 微信小程序appid
  wx-appid: wxappid
  # 微信小程序appsecret
  wx-app-secret: wxappsecret
```
