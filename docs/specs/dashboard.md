# 数据看板

R11；sys_user、shop_order、product；OpenAPI Dashboard。

所有看板查询要求 dashboard:read；拥有 dashboard:overview 权限的商家可查询全站用户、订单、商品、销售额与趋势，其余经营角色仅看自身商品及订单，用户数量返回 null。日期范围 Asia/Shanghai，默认近期 7 天、最大 366 天，按日聚合，空日期补零。订单主表计数避免联表放大；支付时间计收入、退款时间计退款，净销售额等于收入减退款。前端使用 ECharts。

验收：跨日退款计入退款当日、多明细不重复计数、商家隔离、空区间正确。
