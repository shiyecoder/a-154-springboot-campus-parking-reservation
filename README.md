# 基于SpringBoot+Vue的校园安停车位预约管理系统的设计与实现

**项目编号** `A-154`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-154，基于SpringBoot+Vue的校园安停车位预约管理系统的设计与实现」。具体材料以回复为准。

## 项目简介

本系统为高校校园停车管理平台，解决校园内停车难、车位利用不均衡、管理效率低下等问题。系统提供车位在线查询、预约、计费与统一管理功能，优化校园停车资源配置，提升管理效率与用户体验。

为管理员提供车位、预约、公告、菜单、角色、用户等后台管理能力，保证基础数据可维护、业务记录可追溯。

**功能范围覆盖**　车位区域编号、车牌绑定、时段预约锁位、余位实时显示、车牌识别放行、离场自动结算。

#### 适用角色

- **系统管理员(admin)**　系统全部管理权限，包括用户管理、停车场管理、车位管理、订单管理、收费规则管理、数据统计等。
- **停车用户(user)**　校内教职工/学生，可进行车位查询、预约、取消、停车记录查询、费用查询等。
- **角色列表**　分页展示所有角色。
- **新增角色**　填写角色名称、角色编码、角色描述。
- **编辑角色**　修改角色基本信息。
- **分配菜单**　为角色分配可访问的菜单权限（隐藏菜单管理选项）。

#### 核心功能

**用户管理**

- **用户列表**　分页展示所有用户信息，支持按用户名、姓名、手机号搜索。
- **新增用户**　填写用户名、密码、姓名、手机号、邮箱、身份类型（教职工/学生/访客）、角色分配。
- **编辑用户**　修改用户基本信息、角色。

**菜单管理**

- **菜单树展示**　树形结构展示所有菜单。
- **新增菜单**　填写菜单名称、路径、组件、图标、排序号、父级菜单。
- **注意**　在分配菜单时隐藏菜单管理选项。

**停车场管理**

- **停车场列表**　分页展示所有停车场，支持按名称、状态搜索。
- **新增停车场**　填写停车场名称、位置、总车位数、描述信息、停车场图片（图片上传组件）。
- **编辑停车场**　修改停车场信息。

**车位管理**

- **车位列表**　分页展示所有车位，支持按停车场、车位编号、车位类型、状态搜索。
- **新增车位**　选择所属停车场，填写车位编号、车位类型（普通/充电桩/无障碍）、状态。
- **车位状态**　空闲、已预约、已占用、维护中。

**预约管理（管理员）**

- **预约列表**　分页展示所有预约记录，支持按用户、停车场、车位、状态、日期搜索。
- **查看详情**　查看预约详细信息。
- **审核预约**　管理员可审核通过/拒绝预约。
- **取消预约**　管理员可取消预约。

**我的预约（用户端）**

- **车位查询**　查看各停车场可用车位。
- **发起预约**　选择停车场、车位、预约时段。
- **预约记录**　查看个人预约历史，支持分页。
- **取消预约**　取消未开始的预约。

**收费规则管理**

- **规则列表**　分页展示所有收费规则。
- **新增规则**　设定用户类型（校内/校外）、车位类型、计费方式（按小时/按次/按天）、费率。

**订单管理**

- **订单列表**　分页展示所有停车订单，支持按订单号、用户、停车场、状态、日期搜索。
- **订单状态**　待支付、已支付、已取消。

**违规记录管理**

- **违规列表**　分页展示所有违规记录，支持按用户、类型、状态搜索。
- **新增违规**　记录违规信息（超时未签到、超时占位等）。
- **违规类型**　超时未签到、超时占位、未预约占位。

- **新增公告**　填写标题、内容、发布状态。

- **个人信息**　查看和修改个人基本信息（姓名、手机号、邮箱、身份类型）。

菜单根据角色权限动态获取。

#### 系统设计

请求自上而下穿过各层，返回值再自下而上封装。跨域、登录态校验等横切逻辑放在拦截器 / 中间件中统一处理，避免在每个接口里重复编写。

## 界面截图

[![演示视频 00:10](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-154/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-154/01.jpg)
[![演示视频 00:12](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-154/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-154/02.jpg)

[![项目界面 3](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-154/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-154/03.jpg)
[![项目界面 4](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-154/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-154/04.jpg)

[![项目界面 5](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-154/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-154/05.jpg)
[![项目界面 6](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-154/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-154/06.jpg)

[![项目界面 7](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-154/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-154/07.jpg)
[![停车平台工作台](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-154/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-154/08.jpg)

[![校园停车场](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-154/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-154/09.jpg)
[![校园停车场新增表单](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-154/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-154/10.jpg)

图片来自项目原始截图、演示视频截帧、本地运行截图（演示数据）。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-154」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
