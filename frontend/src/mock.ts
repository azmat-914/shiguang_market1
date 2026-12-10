import type { Order, Product, User } from './types'

export const categories = [
  { id: 1, name: '居家美学' }, { id: 2, name: '随身好物' },
  { id: 3, name: '风味食集' }, { id: 4, name: '纸品文具' }
]

export const products: Product[] = [
  [1,'山岚手冲咖啡壶',1,268,18,'耐热玻璃与胡桃木搭配，600ml 容量，适合两人份手冲。'],
  [2,'植物染亚麻托特包',2,189,32,'植物靛蓝染色，宽肩带与内袋设计，轻松容纳日常随身物。'],
  [3,'桂花乌龙冷泡茶',3,78,56,'清雅桂花与焙火乌龙，独立三角茶包，冷热皆宜。'],
  [4,'黄铜随行钢笔',4,158,24,'未经漆饰的黄铜笔身会随使用留下独特光泽。'],
  [5,'手作陶瓷早餐盘',1,128,20,'手工拉坯与釉下彩，每只纹理略有差异。'],
  [6,'折叠晴雨伞',2,139,41,'六骨轻量结构，黑胶防晒涂层，收纳后仅 23cm。'],
  [7,'海盐焦糖曲奇',3,58,65,'法国发酵黄油与海盐焦糖，酥脆不甜腻，12 枚装。'],
  [8,'线装周计划本',4,46,80,'100g 米白书纸，180 度平摊设计，适合钢笔书写。']
].map(([id,name,categoryId,price,stock,description]) => ({
  id: id as number, name: name as string, categoryId: categoryId as number,
  price: price as number, stock: stock as number, description: description as string,
  imageUrl: `/images/p${id}.jpg`, active: true
}))

export const demoUser: User = { id: 2, email: 'demo@shiguang.shop', nickname: '拾光会员', role: 'customer' }
export const adminUser: User = { id: 1, email: 'admin@shiguang.shop', nickname: '店铺管理员', role: 'admin' }
export const initialOrders: Order[] = [{
  id: 1, orderNo: 'SG202612010001', receiverName: '陈拾光', phone: '13800000002',
  address: '上海市静安区常德路88号', totalAmount: 346, status: 'COMPLETED',
  createdAt: '2026-12-01T11:08:00',
  items: [
    { productId: 1, productName: '山岚手冲咖啡壶', imageUrl: products[0].imageUrl, unitPrice: 268, quantity: 1, subtotal: 268 },
    { productId: 3, productName: '桂花乌龙冷泡茶', imageUrl: products[2].imageUrl, unitPrice: 78, quantity: 1, subtotal: 78 }
  ]
}]
