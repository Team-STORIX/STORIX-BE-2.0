
package com.storix.domain.domains.feed.exception;

import com.storix.common.code.ErrorCode;
import com.storix.common.exception.STORIXCodeException;
import com.storix.common.exception.STORIXSingletonException;

public class DuplicateFeedReplyReportException extends STORIXSingletonException {

  public static final STORIXCodeException EXCEPTION = new DuplicateFeedReplyReportException();

  private DuplicateFeedReplyReportException() { super(ErrorCode.DUPLICATE_FEED_REPLY_USER_REPORT);}
}
