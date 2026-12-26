package io.github.drugjangsu.sfas.experiment;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class MoneyTypeExperimentTest {

    @Test
    void double_addition() {
        // 질문 1: double로 0.1 + 0.2를 계산하면 0.3과 같은가? → 다르다
        double sum = 0.1 + 0.2;
        System.out.println("0.1 + 0.2 = " + sum);

        assertThat(sum == 0.3).isFalse();
    }

    @Test
    void bigDecimal_madeFromDouble() {
        // 질문 2: double 0.1로 만든 BigDecimal은 글자 "0.1"로 만든 것과 같은가? → 다르다
        BigDecimal fromDouble = new BigDecimal(0.1);
        BigDecimal fromString = new BigDecimal("0.1");
        System.out.println("new BigDecimal(0.1)   = " + fromDouble);
        System.out.println("new BigDecimal(\"0.1\") = " + fromString);

        assertThat(fromDouble.equals(fromString)).isFalse();
    }

    @Test
    void bigDecimal_equalsAndCompareTo() {
        // 질문 3: BigDecimal은 1000과 1000.00을 같다고 보는가?
        BigDecimal a = new BigDecimal("1000");
        BigDecimal b = new BigDecimal("1000.00");

        // equals는 자릿수까지 본다 → 다르다
        assertThat(a.equals(b)).isFalse();
        // compareTo는 크기만 본다 → 같다 (0이면 "크기가 같다"는 뜻)
        assertThat(a.compareTo(b) == 0).isTrue();
    }

    @Test
    void long_comparison() {
        // 비교: long은 1000과 1000을 그냥 같다고 본다
        long a = 1_000L;
        long b = 1_000L;

        assertThat(a == b).isTrue();
    }
}