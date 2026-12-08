/**
 * 用 ArkUI 基础图形绘制的打印机示意图（替代产品照片）。
 * 支持小俏印 2Pro（米白）、小俏印 2（白+酒红）等配色。
 */
@Component
export struct PrinterIllustration {
  @Prop bodyColor: string = '#F2EFE7';
  @Prop accentColor: string = '#C9A227';
  @Prop widthValue: number = 230;
  @Prop newBadge: boolean = false;

  build() {
    Stack() {
      // 机身主体
      Column() {
        // 顶部盖子和指示灯区域
        Row() {
          Row({ space: 8 }) {
            Circle({ width: 5, height: 5 }).fill('#B0AFA8')
            Circle({ width: 5, height: 5 }).fill('#B0AFA8')
            Circle({ width: 5, height: 5 }).fill(this.accentColor)
            Circle({ width: 5, height: 5 }).fill('#B0AFA8')
          }
          .margin({ left: 16, top: 12 })

          Blank()

          Text('FUJIFILM')
            .fontSize(8)
            .fontWeight(FontWeight.Bold)
            .fontColor('#7A7A7A')
            .margin({ right: 14, top: 12 })
        }
        .width('100%')
        .height(34)

        // 出纸口（内凹的深色矩形）
        Column()
          .width('78%')
          .height(this.widthValue * 0.48)
          .backgroundColor('#FAFAF8')
          .border({ width: 1, color: '#E2DFD6' })
          .borderRadius(6)
          .margin({ top: 2 })

        // 前盖（半圆角矩形）
        Column() {
          Row()
            .width(60)
            .height(4)
            .backgroundColor(this.accentColor)
            .borderRadius(2)
            .margin({ top: 8 })
        }
        .width('78%')
        .height(this.widthValue * 0.34)
        .backgroundColor('#FFFFFF')
        .border({ width: 1, color: '#E2DFD6' })
        .borderRadius(10)
        .margin({ top: 6 })
      }
      .width(this.widthValue)
      .height(this.widthValue * 0.82)
      .backgroundColor(this.bodyColor)
      .borderRadius(14)
      .border({ width: 1, color: '#E5E2DA' })
      .shadow({ radius: 12, color: '#1A000000', offsetX: 0, offsetY: 6 })

      // 顶部的纸盒示意
      Column()
        .width(this.widthValue * 0.28)
        .height(10)
        .backgroundColor('#DDD9CF')
        .borderRadius({ topLeft: 4, topRight: 4 })
        .translate({ y: -this.widthValue * 0.41 })

      // new 标签
      if (this.newBadge) {
        Text('new')
          .fontSize(10)
          .fontColor('#C9A227')
          .border({ width: 1, color: '#E5D5A8' })
          .borderRadius(20)
          .padding({ left: 8, right: 8, top: 2, bottom: 2 })
          .rotate({ angle: -18 })
          .translate({ x: this.widthValue * 0.52, y: -this.widthValue * 0.34 })
      }
    }
    .width(this.widthValue)
    .height(this.widthValue * 0.9)
  }
}
