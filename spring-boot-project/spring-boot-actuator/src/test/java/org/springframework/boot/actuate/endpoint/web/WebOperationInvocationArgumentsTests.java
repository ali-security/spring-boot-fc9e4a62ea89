/*
 * Copyright 2012-2020 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.boot.actuate.endpoint.web;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link WebOperationInvocationArguments}.
 *
 * @author Phillip Webb
 */
class WebOperationInvocationArgumentsTests {

	private final WebOperationRequestPredicate requestPredicate = new WebOperationRequestPredicate("/root/{one}/{*two}",
			WebEndpointHttpMethod.POST, Collections.singletonList("application/json"),
			Collections.singletonList("application/json"));

	private final WebOperation webOperation;

	WebOperationInvocationArgumentsTests() {
		this.webOperation = mock(WebOperation.class);
		given(this.webOperation.getRequestPredicate()).willReturn(this.requestPredicate);
	}

	@Test
	void getWhenBuiltWithQueryParameters() {
		Map<String, Object> result = WebOperationInvocationArguments.get(this.webOperation, (invocationArguments) -> {
			Map<String, Object> queryParameters = new LinkedHashMap<>();
			queryParameters.put("a", "A");
			queryParameters.put("b", new String[] { "B" });
			queryParameters.put("c", Collections.singletonList("C"));
			queryParameters.put("d", Arrays.asList("D", "DD"));
			invocationArguments.queryParameters(queryParameters);
		});
		assertThat(result).containsOnlyKeys("a", "b", "c", "d");
		assertThat(result.get("a")).isEqualTo("A");
		assertThat(result.get("b")).isEqualTo("B");
		assertThat(result.get("c")).isEqualTo("C");
		assertThat(result.get("d")).isEqualTo(Arrays.asList("D", "DD"));
	}

	@Test
	void getWhenBuiltWithPathParameters() {
		Map<String, Object> result = WebOperationInvocationArguments.get(this.webOperation, (invocationArguments) -> {
			Map<String, Object> pathParameters = new LinkedHashMap<>();
			pathParameters.put("a", "A");
			pathParameters.put("b", new String[] { "B" });
			pathParameters.put("c", Collections.singletonList("C"));
			pathParameters.put("d", Arrays.asList("D", "DD"));
			invocationArguments.pathParameters(pathParameters);
		});
		assertThat(result).containsOnlyKeys("a", "b", "c", "d");
		assertThat(result.get("a")).isEqualTo("A");
		assertThat(result.get("b")).isEqualTo("B");
		assertThat(result.get("c")).isEqualTo("C");
		assertThat(result.get("d")).isEqualTo(Arrays.asList("D", "DD"));
	}

	@Test
	void getWhenBuiltWithBody() {
		Map<String, Object> result = WebOperationInvocationArguments.get(this.webOperation, (invocationArguments) -> {
			Map<String, String> body = new LinkedHashMap<>();
			body.put("a", "A");
			body.put("b", "B");
			invocationArguments.body(body);
		});
		assertThat(result).containsOnlyKeys("a", "b");
		assertThat(result.get("a")).isEqualTo("A");
		assertThat(result.get("b")).isEqualTo("B");
	}

	@Test
	void getWhenBuiltWithRemainingPathSeqments() {
		Map<String, Object> result = WebOperationInvocationArguments.get(this.webOperation,
				(invocationArguments) -> invocationArguments
						.remainPathSegments((variable) -> new String[] { "T", "W", "O" }));
		assertThat(result).containsOnlyKeys("two");
		assertThat(result.get("two")).isEqualTo(new String[] { "T", "W", "O" });
	}

	@Test
	void getWhenBuiltWithNonEmptyPathSegmentAndClashingQueryParameterUsesPathSegment() {
		Map<String, Object> result = WebOperationInvocationArguments.get(this.webOperation, (invocationArguments) -> {
			invocationArguments.queryParameters(Collections.singletonMap("two", "2"));
			invocationArguments.remainPathSegments((variable) -> new String[] { "T", "W", "O" });
		});
		assertThat(result).containsOnlyKeys("two");
		assertThat(result.get("two")).isEqualTo(new String[] { "T", "W", "O" });
	}

	@Test
	void getWhenBuiltWithNonEmptyPathSegmentAndClashingPathParameterUsesPathSegment() {
		Map<String, Object> result = WebOperationInvocationArguments.get(this.webOperation, (invocationArguments) -> {
			invocationArguments.pathParameters(Collections.singletonMap("two", "2"));
			invocationArguments.remainPathSegments((variable) -> new String[] { "T", "W", "O" });
		});
		assertThat(result).containsOnlyKeys("two");
		assertThat(result.get("two")).isEqualTo(new String[] { "T", "W", "O" });
	}

	@Test
	void getWhenBuiltWithNonEmptyPathSegmentAndClashingBodyUsesPathSegment() {
		Map<String, Object> result = WebOperationInvocationArguments.get(this.webOperation, (invocationArguments) -> {
			invocationArguments.body(Collections.singletonMap("two", "2"));
			invocationArguments.remainPathSegments((variable) -> new String[] { "T", "W", "O" });
		});
		assertThat(result).containsOnlyKeys("two");
		assertThat(result.get("two")).isEqualTo(new String[] { "T", "W", "O" });
	}

	@Test
	void getWhenBuiltWithPathParameterAndClashingQueryParameterUsesPathParameter() {
		Map<String, Object> result = WebOperationInvocationArguments.get(this.webOperation, (invocationArguments) -> {
			invocationArguments.queryParameters(Collections.singletonMap("one", "query"));
			invocationArguments.pathParameters(Collections.singletonMap("one", "path"));
		});
		assertThat(result).containsOnlyKeys("one");
		assertThat(result.get("one")).isEqualTo("path");
	}

	@Test
	void getWhenHasGetMatchAllRemainingPathSegmentsVariableButNoRemainPathSegmentsRemovesQueryParameter() {
		Map<String, Object> result = WebOperationInvocationArguments.get(this.webOperation,
				(invocationArguments) -> invocationArguments.pathParameters(Collections.singletonMap("two", "2")));
		assertThat(result).doesNotContainKey("two");
	}

}
