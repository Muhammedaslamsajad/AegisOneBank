package com.aegisone.creditcard.api.issuecard.service;

import com.aegisone.creditcard.api.issuecard.dto.IssueCardRequest;
import com.aegisone.creditcard.api.issuecard.dto.IssueCardResponse;

public interface IssueCardService {

    IssueCardResponse issueCard(IssueCardRequest request);
}
