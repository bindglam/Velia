package io.github.bindglam.velia.style;

/**
 * Pointer hit-testing participation mode for an element.
 *
 * <p>요소의 포인터 적중 테스트(hit-testing) 참여 모드입니다.</p>
 */
public enum PointerEvents {
    /**
     * Participates in pointer hit-testing and receives pointer events.
     *
     * <p>포인터 적중 테스트에 참여하고 포인터 이벤트를 수신합니다.</p>
     */
    AUTO,
    /**
     * Ignored during pointer hit-testing so events pass through to underlying elements.
     *
     * <p>포인터 적중 테스트에서 무시되어 이벤트가 아래 요소로 통과합니다.</p>
     */
    NONE
}
