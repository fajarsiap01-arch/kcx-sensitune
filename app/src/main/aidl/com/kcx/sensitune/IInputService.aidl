package com.kcx.sensitune;
interface IInputService {
    void injectDown(float x, float y, long downTime);
    void injectMove(float x, float y, long downTime, long eventTime);
    void injectUp(float x, float y, long downTime, long eventTime);
    void injectSwipe(float x0, float y0, float x1, float y1, long durationMs);
    boolean isReady();
    void destroy();
}
