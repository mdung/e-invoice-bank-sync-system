import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useNavigate } from 'react-router-dom'
import {
  Box,
  Button,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  TextField,
  Chip,
  IconButton,
} from '@mui/material'
import { Add as AddIcon, Visibility as ViewIcon } from '@mui/icons-material'
import { api } from '../../api/axios'

export default function Invoices() {
  const [status, setStatus] = useState('')
  const navigate = useNavigate()
  const queryClient = useQueryClient()

  const { data: invoices = [] } = useQuery({
    queryKey: ['invoices', status],
    queryFn: async () => {
      const response = await api.get('/invoices', { params: { status: status || undefined } })
      return response.data.data
    },
  })

  const approveMutation = useMutation({
    mutationFn: (id) => api.post(`/invoices/${id}/approve`),
    onSuccess: () => queryClient.invalidateQueries(['invoices']),
  })

  const sendMutation = useMutation({
    mutationFn: (id) => api.post(`/invoices/${id}/send`),
    onSuccess: () => queryClient.invalidateQueries(['invoices']),
  })

  const getStatusColor = (status) => {
    const colors = {
      DRAFT: 'default',
      APPROVED: 'info',
      SENT: 'warning',
      PAID: 'success',
      PARTIALLY_PAID: 'warning',
      CANCELLED: 'error',
    }
    return colors[status] || 'default'
  }

  return (
    <div>
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
        <h2>Invoices</h2>
        <Box>
          <TextField
            size="small"
            select
            label="Status"
            value={status}
            onChange={(e) => setStatus(e.target.value)}
            SelectProps={{ native: true }}
            sx={{ mr: 2, minWidth: 150 }}
          >
            <option value="">All</option>
            <option value="DRAFT">Draft</option>
            <option value="APPROVED">Approved</option>
            <option value="SENT">Sent</option>
            <option value="PAID">Paid</option>
            <option value="PARTIALLY_PAID">Partially Paid</option>
            <option value="CANCELLED">Cancelled</option>
          </TextField>
          <Button
            variant="contained"
            startIcon={<AddIcon />}
            onClick={() => navigate('/invoices/new')}
          >
            Create Invoice
          </Button>
        </Box>
      </Box>

      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Invoice Number</TableCell>
              <TableCell>Customer</TableCell>
              <TableCell>Issue Date</TableCell>
              <TableCell>Due Date</TableCell>
              <TableCell>Total Amount</TableCell>
              <TableCell>Status</TableCell>
              <TableCell>Actions</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {invoices.map((invoice) => (
              <TableRow key={invoice.id}>
                <TableCell>{invoice.invoiceNumber}</TableCell>
                <TableCell>{invoice.customerName}</TableCell>
                <TableCell>{invoice.issueDate}</TableCell>
                <TableCell>{invoice.dueDate}</TableCell>
                <TableCell>${invoice.totalAmount}</TableCell>
                <TableCell>
                  <Chip label={invoice.status} color={getStatusColor(invoice.status)} size="small" />
                </TableCell>
                <TableCell>
                  <IconButton size="small" onClick={() => navigate(`/invoices/${invoice.id}`)}>
                    <ViewIcon />
                  </IconButton>
                  {invoice.status === 'DRAFT' && (
                    <Button size="small" onClick={() => approveMutation.mutate(invoice.id)}>
                      Approve
                    </Button>
                  )}
                  {invoice.status === 'APPROVED' && (
                    <Button size="small" onClick={() => sendMutation.mutate(invoice.id)}>
                      Send
                    </Button>
                  )}
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>
    </div>
  )
}

