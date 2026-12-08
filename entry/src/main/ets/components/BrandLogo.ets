/**
 * 品牌标识（近似还原，仅供原型演示；商用请替换为官方授权素材）。
 */
@Component
export struct FujiLogo {
  @Prop logoSize: number = 34;

  build() {
    Row() {
      Text('FUJI')
        .fontSize(this.logoSize)
        .fontWeight(FontWeight.Bolder)
        .fontColor('#1A1A1A')
        .letterSpacing(-1)
      Text('I')
        .fontSize(this.logoSize)
        .fontWeight(FontWeight.Bolder)
        .fontColor('#E60012')
        .letterSpacing(-1)
      Text('FILM')
        .fontSize(this.logoSize)
        .fontWeight(FontWeight.Bolder)
        .fontColor('#1A1A1A')
        .letterSpacing(-1)
    }
    .justifyContent(FlexAlign.Center)
  }
}

@Component
export struct PrinciaoLogo {
  @Prop logoSize: number = 26;

  build() {
    Row() {
      Text('Princiao')
        .fontSize(this.logoSize)
        .fontWeight(FontWeight.Lighter)
        .fontColor('#3A3A3A')
        .letterSpacing(1)
      // 彩色圆点（品牌六色环意象）
      Row({ space: 2 }) {
        Circle({ width: this.logoSize * 0.28, height: this.logoSize * 0.28 }).fill('#E4002B')
        Circle({ width: this.logoSize * 0.28, height: this.logoSize * 0.28 }).fill('#F7A800')
        Circle({ width: this.logoSize * 0.28, height: this.logoSize * 0.28 }).fill('#0099D8')
        Circle({ width: this.logoSize * 0.28, height: this.logoSize * 0.28 }).fill('#7AC143')
      }
      .margin({ left: 4, right: 6 })
      Text('SMART')
        .fontSize(this.logoSize * 0.72)
        .fontWeight(FontWeight.Bold)
        .fontColor('#3A3A3A')
        .letterSpacing(2)
    }
    .justifyContent(FlexAlign.Center)
  }
}
