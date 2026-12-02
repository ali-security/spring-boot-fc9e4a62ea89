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
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

import org.springframework.boot.actuate.endpoint.InvocationContext;

/**
 * Utility that can be used to get arguments for an {@link InvocationContext} from a web
 * request. Provides consistent resolution logic, regardless of the underlying technology.
 *
 * @author Phillip Webb
 * @since 2.3.6
 */
public final class WebOperationInvocationArguments {

	private WebOperationInvocationArguments() {
	}

	/**
	 * Get invocation arguments.
	 * @param webOperation the source web operation
	 * @param invocationArguments callback used to supply a builder with data
	 * @return the invocation arguments
	 */
	public static Map<String, Object> get(WebOperation webOperation, Consumer<Builder> invocationArguments) {
		Builder builder = new Builder(webOperation.getRequestPredicate());
		invocationArguments.accept(builder);
		return builder.build();
	}

	/**
	 * Builder used to create invocation arguments from the various parts of a web
	 * request.
	 */
	public static class Builder {

		private final WebOperationRequestPredicate requestPredicate;

		private Map<String, ?> queryParameters;

		private Map<String, ?> pathParameters;

		private Map<String, ?> body;

		private Function<String, String[]> remainPathSegments;

		Builder(WebOperationRequestPredicate requestPredicate) {
			this.requestPredicate = requestPredicate;
		}

		/**
		 * Include elements from the request query parameters.
		 * @param queryParameters a map of query parameters (values may be a
		 * {@code String}, {@code String[]} or {@code List<String>}
		 */
		public void queryParameters(Map<String, ?> queryParameters) {
			this.queryParameters = queryParameters;
		}

		/**
		 * Include elements from the request path parameters.
		 * @param pathParameters a map of path parameters (values may be a {@code String},
		 * {@code String[]} or {@code List<String>}
		 */
		public void pathParameters(Map<String, ?> pathParameters) {
			this.pathParameters = pathParameters;
		}

		/**
		 * Include elements from the request body.
		 * @param body the body or {@code null}
		 */
		public void body(Map<String, ?> body) {
			this.body = body;
		}

		/**
		 * Include the remaining path segments if needed.
		 * @param remainPathSegments a function to provide the segments given the
		 * {@code matchAllRemainingPathSegmentsVariable}
		 */
		public void remainPathSegments(Function<String, String[]> remainPathSegments) {
			this.remainPathSegments = remainPathSegments;
		}

		Map<String, Object> build() {
			Map<String, Object> arguments = new LinkedHashMap<>();
			arguments.putAll(flattenMap(this.queryParameters));
			arguments.putAll(flattenMap(this.pathParameters));
			if (this.body != null) {
				arguments.putAll(this.body);
			}
			String matchAllVariable = this.requestPredicate.getMatchAllRemainingPathSegmentsVariable();
			if (matchAllVariable != null) {
				arguments.remove(matchAllVariable);
				if (this.remainPathSegments != null) {
					arguments.put(matchAllVariable, this.remainPathSegments.apply(matchAllVariable));
				}
			}
			return Collections.unmodifiableMap(arguments);
		}

		private Map<String, Object> flattenMap(Map<String, ?> map) {
			if (map == null) {
				return Collections.emptyMap();
			}
			Map<String, Object> result = new LinkedHashMap<>();
			map.forEach((name, values) -> result.put(name, flattenValue(values)));
			return result;
		}

		private Object flattenValue(Object value) {
			if (value instanceof String[]) {
				String[] array = (String[]) value;
				return (array.length != 1) ? Collections.unmodifiableList(Arrays.asList(array)) : array[0];
			}
			if (value instanceof List<?>) {
				List<?> list = (List<?>) value;
				return (list.size() != 1) ? Collections.unmodifiableList(list) : list.get(0);
			}
			return value;
		}

	}

}
