(function () {
    // 设置rem基准值
    var win = window;
    var html = document.documentElement;
    var timer = null;

    function setRem() {
        var width = html.getBoundingClientRect().width;
        width = Math.min(width, 420 * window.devicePixelRatio);
        // 真实尺寸除以100，基于750设计稿
        var rem = width / 7.50;
        win.rem = rem;
        html.style.fontSize = rem + 'px';

    }

    var resizeEventName = 'orientationchange' in window ? 'orientationchange' : 'resize';
    win.addEventListener(resizeEventName, function() {
        clearTimeout(timer);
        timer = setTimeout(setRem, 100);
    }, false);

    setRem();

})();