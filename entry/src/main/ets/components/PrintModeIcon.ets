/**
 * 四种打印模式的线性图标（用 ArkUI 图形绘制，近似还原）。
 * 源码当前主页 fragment_main_new3.xml 有 4 个入口：general/puzzle/document/stencil printing。
 * 源码图标均为位图 mipmap，此处以线性图形近似表达语义（非臆造流程）。
 */
@Component
export struct ModeIcon {
  @Prop kind: string = 'normal'; // normal / collage / id / template
  @Prop color: string = '#8A8A8A';
  @Prop boxSize: number = 52;

  build() {
    Stack() {
      if (this.kind === 'normal') {
        this.NormalIcon()
      } else if (this.kind === 'collage') {
        this.CollageIcon()
      } else if (this.kind === 'id') {
        this.IdIcon()
      } else {
        this.TemplateIcon()
      }
    }
    .width(this.boxSize)
    .height(this.boxSize)
  }

  @Builder
  NormalIcon() {
    Column() {
      // 相框外框
      Column() {
        // 山 + 太阳
        Stack() {
          Circle({ width: 8, height: 8 }).fill(this.color).translate({ x: 10, y: -6 })
          Path()
            .width(30)
            .height(18)
            .commands('M0 18 L10 6 L16 12 L22 7 L30 18 Z')
            .fill(this.color)
        }
        .width('100%')
        .height('100%')
        .alignContent(Alignment.Bottom)
      }
      .width(this.boxSize * 0.62)
      .height(this.boxSize * 0.6)
      .border({ width: 2, color: this.color })
      .justifyContent(FlexAlign.Center)
      .alignItems(HorizontalAlign.Center)

      // 出纸口
      Row()
        .width(this.boxSize * 0.48)
        .height(6)
        .border({ width: 2, color: this.color })
        .margin({ top: 2 })
    }
  }

  @Builder
  CollageIcon() {
    Column() {
      Row({ space: 4 }) {
        Column() {
          Row().width('100%').height(1).backgroundColor(this.color)
          Row().width('100%').height(1).backgroundColor(this.color)
        }
        .width(this.boxSize * 0.34)
        .height(this.boxSize * 0.66)
        .border({ width: 2, color: this.color })

        Column() {
          Row().width('100%').height(1).backgroundColor(this.color)
          Row().width('100%').height(1).backgroundColor(this.color)
        }
        .width(this.boxSize * 0.24)
        .height(this.boxSize * 0.66)
        .border({ width: 2, color: this.color })
      }
    }
  }

  @Builder
  IdIcon() {
    Column() {
      Column() {
        // 人像：头 + 肩
        Circle({ width: 12, height: 12 })
          .fill(this.color)
          .margin({ top: 8 })
        Column()
          .width(24)
          .height(12)
          .backgroundColor(this.color)
          .borderRadius({ topLeft: 12, topRight: 12 })
          .margin({ top: 3 })
      }
      .width(this.boxSize * 0.62)
      .height(this.boxSize * 0.6)
      .border({ width: 2, color: this.color })
      .justifyContent(FlexAlign.Start)
      .alignItems(HorizontalAlign.Center)

      Row()
        .width(this.boxSize * 0.48)
        .height(6)
        .border({ width: 2, color: this.color })
        .margin({ top: 2 })
    }
  }

  @Builder
  TemplateIcon() {
    Column() {
      Column() {
        Circle({ width: 10, height: 10 }).fill(this.color).margin({ top: 4 })
        Row()
          .width(22)
          .height(2)
          .backgroundColor(this.color)
          .margin({ top: 4 })
        Row()
          .width(18)
          .height(2)
          .backgroundColor(this.color)
          .margin({ top: 3 })
        Row()
          .width(22)
          .height(2)
          .backgroundColor(this.color)
          .margin({ top: 3 })
      }
      .width(this.boxSize * 0.62)
      .height(this.boxSize * 0.6)
      .border({ width: 2, color: this.color })
      .justifyContent(FlexAlign.Start)
      .alignItems(HorizontalAlign.Center)

      Row()
        .width(this.boxSize * 0.48)
        .height(6)
        .border({ width: 2, color: this.color })
        .margin({ top: 2 })
    }
  }
}
